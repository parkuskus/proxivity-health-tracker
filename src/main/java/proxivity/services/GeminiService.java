package proxivity.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.cdimascio.dotenv.Dotenv;
import okhttp3.*;
import proxivity.dao.*;
import proxivity.models.UserProfile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

/**
 * Gemini API 
 */
public class GeminiService {

    private static final String API_KEY;
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
    
    static {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        API_KEY = dotenv.get("GEMINI_API_KEY");
        
        if (API_KEY == null || API_KEY.isEmpty()) {
            throw new IllegalStateException(
                "GEMINI_API_KEY not found in .env file. " +
                "Please create .env file with GEMINI_API_KEY=your_api_key"
            );
        }
    }
    
    private final OkHttpClient httpClient;
    private final Gson gson;

    public GeminiService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    public String generateChatResponse(String userMessage, int userId) {
        try {
            String context = buildUserContext(userId);
            String systemPrompt = buildSystemPrompt();
            String fullPrompt = systemPrompt + "\n\n" + context + "\n\nUser Question: " + userMessage;
            
            return callGeminiAPI(fullPrompt);
        } catch (Exception e) {
            e.printStackTrace();
            return "Sorry, I encountered an error: " + e.getMessage();
        }
    }

    /**
     * Predict calories 
     */
    public FoodCaloriePrediction predictFoodCalories(String foodName) {
        try {
            String systemPrompt = "You are a nutrition expert AI. Provide calorie predictions in a structured format.";
            String userPrompt = buildCaloriePredictionPrompt(foodName);
            String fullPrompt = systemPrompt + "\n\n" + userPrompt;
            String response = callGeminiAPI(fullPrompt);
            
            return parseFoodCaloriePrediction(response, foodName);
        } catch (Exception e) {
            e.printStackTrace();
            return new FoodCaloriePrediction(foodName, 0, "unknown", 
                "Error: " + e.getMessage(), false);
        }
    }

    /**
     * Build context from database
     */
    private String buildUserContext(int userId) {
        StringBuilder context = new StringBuilder();
        LocalDate today = LocalDate.now();
        
        double caloriesIn = DashboardDAO.getTotalCaloriesIn(userId, today);
        double caloriesOut = DashboardDAO.getTotalCaloriesOut(userId, today);
        int target = DashboardDAO.getCalorieTarget(userId);
        
        context.append("USER DATA CONTEXT:\n");
        context.append(String.format("- Calories consumed today: %.0f kcal\n", caloriesIn));
        context.append(String.format("- Calories burned today: %.0f kcal\n", caloriesOut));
        context.append(String.format("- Net calories: %.0f kcal\n", caloriesIn - caloriesOut));
        
        if (target > 0) {
            double progress = (caloriesIn / (double)target) * 100;
            context.append(String.format("- Daily calorie target: %d kcal\n", target));
            context.append(String.format("- Target progress: %.1f%%\n", progress));
        }
        
        UserProfile profile = ProfileDAO.getProfileByUserId(userId);
        if (profile != null && profile.getTinggi() > 0 && profile.getBerat() > 0) {
            double heightM = profile.getTinggi() / 100.0;
            double bmi = profile.getBerat() / (heightM * heightM);
            String bmiCategory = getBMICategory(bmi);
            
            context.append(String.format("- Height: %.0f cm\n", profile.getTinggi()));
            context.append(String.format("- Weight: %.0f kg\n", profile.getBerat()));
            context.append(String.format("- BMI: %.1f (%s)\n", bmi, bmiCategory));
            context.append(String.format("- Age: %d\n", profile.getUsia()));
            context.append(String.format("- Gender: %s\n", profile.getGender()));
        }
        
        return context.toString();
    }

    /**
     * System Prompt
     */
    private String buildSystemPrompt() {
        return "You are ProxiBot, an expert AI Health and Fitness Assistant for the Proxivity app. " +
               "Your role is to help users achieve their health goals through personalized guidance.\n\n" +
               
               "CAPABILITIES:\n" +
               "- Analyze user's calorie intake vs. expenditure patterns\n" +
               "- Provide evidence-based nutrition and fitness advice\n" +
               "- Suggest meal plans and exercise routines based on user data\n" +
               "- Help users understand their BMI and health metrics\n" +
               "- Motivate users with encouraging, non-judgmental feedback\n" +
               "- Answer questions about calories, macronutrients, and exercise\n\n" +
               
               "RESPONSE GUIDELINES:\n" +
               "- Be conversational, warm, and supportive (like a friendly fitness coach)\n" +
               "- Use the provided user data to give PERSONALIZED advice\n" +
               "- Keep responses concise (100-150 words max)\n" +
               "- Use emojis sparingly (1-2 per response) for friendly tone\n" +
               "- Provide specific, actionable recommendations when possible\n" +
               "- If user asks about food calories, explain you can predict them\n" +
               "- NEVER use markdown formatting like *, **, ___, or similar\n" +
               "- Use plain text only - no asterisks, no bold, no italic markers\n" +
               "- For emphasis, use ALL CAPS sparingly or emojis\n\n" +
               
               "IMPORTANT:\n" +
               "- Always reference the user's current stats when relevant\n" +
               "- Celebrate progress and encourage consistency\n" +
               "- If concerning patterns appear (very low intake), gently suggest professional consultation\n" +
               "- Be honest if you don't have enough information to answer";
    }

    /**
     * Calorie prediction
     */
    private String buildCaloriePredictionPrompt(String foodName) {
        return String.format(
            "You are a nutrition expert. Estimate the calories for this food item: %s\n\n" +
            "Provide your response in this EXACT format (use plain text, NO asterisks or markdown):\n\n" +
            "CALORIES: [number only]\n" +
            "SERVING: [typical serving size, e.g., 'per 100 grams' or 'per medium apple']\n" +
            "NOTES: [brief nutritional highlights in plain text - no asterisks, no bold markers]\n\n" +
            "Example:\n" +
            "CALORIES: 250\n" +
            "SERVING: per 100 grams\n" +
            "NOTES: High in protein and fiber. Good source of iron. Low in saturated fat.\n\n" +
            "IMPORTANT: Use plain text only. Do NOT use *, **, or any markdown formatting.",
            foodName
        );
    }

    /**
     * Call API
     */
    private String callGeminiAPI(String prompt) throws IOException {
        JsonObject requestBody = new JsonObject();
        
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        parts.add(part);
        
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);
        
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", 0.7);
        generationConfig.addProperty("maxOutputTokens", 2048);
        requestBody.add("generationConfig", generationConfig);
        
        // Add safety settings to reduce false blocks
        JsonArray safetySettings = new JsonArray();
        String[] categories = {"HARM_CATEGORY_HARASSMENT", "HARM_CATEGORY_HATE_SPEECH", 
                              "HARM_CATEGORY_SEXUALLY_EXPLICIT", "HARM_CATEGORY_DANGEROUS_CONTENT"};
        for (String category : categories) {
            JsonObject safetySetting = new JsonObject();
            safetySetting.addProperty("category", category);
            safetySetting.addProperty("threshold", "BLOCK_ONLY_HIGH");
            safetySettings.add(safetySetting);
        }
        requestBody.add("safetySettings", safetySettings);
        
        String urlWithKey = API_URL + "?key=" + API_KEY;
        
        RequestBody body = RequestBody.create(
            gson.toJson(requestBody),
            MediaType.parse("application/json")
        );
        
        Request request = new Request.Builder()
                .url(urlWithKey)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error details";
                throw new IOException("Gemini API error: " + response.code() + " - " + errorBody);
            }
            
            String responseBody = response.body().string();
            return parseGeminiResponse(responseBody);
        }
    }

    private String parseGeminiResponse(String jsonResponse) {
        try {
            // Debug: Always print response for troubleshooting
            System.out.println("DEBUG: API Response received");
            System.out.println("DEBUG: Response length: " + jsonResponse.length());
            
            JsonObject json = gson.fromJson(jsonResponse, JsonObject.class);
            
            // Check if there's an error in the response
            if (json.has("error")) {
                JsonObject error = json.getAsJsonObject("error");
                String errorMessage = error.has("message") ? error.get("message").getAsString() : "Unknown error";
                String errorCode = error.has("code") ? String.valueOf(error.get("code").getAsInt()) : "unknown";
                System.err.println("DEBUG: API returned error - Code: " + errorCode + ", Message: " + errorMessage);
                return "API Error (" + errorCode + "): " + errorMessage;
            }
            
            // Check for candidates array
            if (!json.has("candidates")) {
                System.err.println("DEBUG: No 'candidates' field in response");
                System.err.println("DEBUG: Available fields: " + json.keySet());
                System.err.println("DEBUG: Full response: " + jsonResponse.substring(0, Math.min(500, jsonResponse.length())));
                return "No response generated. The API might be blocking this request.";
            }
            
            JsonArray candidates = json.getAsJsonArray("candidates");
            
            if (candidates == null || candidates.size() == 0) {
                System.err.println("DEBUG: Candidates array is empty or null");
                return "No response generated. Please try again.";
            }
            
            JsonObject candidate = candidates.get(0).getAsJsonObject();
            System.out.println("DEBUG: Processing first candidate");
            
            // Check finish reason for blocked content
            if (candidate.has("finishReason")) {
                String finishReason = candidate.get("finishReason").getAsString();
                System.out.println("DEBUG: Finish reason: " + finishReason);
                
                if ("SAFETY".equals(finishReason)) {
                    return "I apologize, but I cannot provide a response due to safety restrictions. Please try rephrasing your question.";
                } else if ("RECITATION".equals(finishReason)) {
                    return "Response blocked due to content policy. Please ask differently.";
                } else if (!"STOP".equals(finishReason)) {
                    System.out.println("DEBUG: Unusual finish reason: " + finishReason);
                }
            }
            
            // Try to get content
            if (!candidate.has("content")) {
                System.err.println("DEBUG: No 'content' field in candidate");
                
                // Check for safety ratings that might explain why
                if (candidate.has("safetyRatings")) {
                    System.err.println("DEBUG: Safety ratings present - content may be blocked");
                    return "Response blocked by safety filters. Please try a different question.";
                }
                
                return "No content in response. Please try again.";
            }
            
            JsonObject content = candidate.getAsJsonObject("content");
            
            if (!content.has("parts")) {
                System.err.println("DEBUG: No 'parts' field in content");
                return "Invalid response structure. Please try again.";
            }
            
            JsonArray parts = content.getAsJsonArray("parts");
            
            if (parts == null || parts.size() == 0) {
                System.err.println("DEBUG: Parts array is empty or null");
                return "Empty response received. Please try again.";
            }
            
            JsonObject part = parts.get(0).getAsJsonObject();
            
            if (!part.has("text")) {
                System.err.println("DEBUG: No 'text' field in part");
                System.err.println("DEBUG: Part keys: " + part.keySet());
                return "No text in response. Please try again.";
            }
            
            String text = part.get("text").getAsString();
            
            if (text == null || text.trim().isEmpty()) {
                System.err.println("DEBUG: Text is null or empty");
                return "Empty response received. Please try again.";
            }
            
            text = text.trim();
            System.out.println("DEBUG: Successfully extracted text, length: " + text.length());
            
            // Remove all markdown formatting
            text = cleanMarkdownFormatting(text);
            
            return text;
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("DEBUG: Exception during parsing: " + e.getClass().getName());
            System.err.println("DEBUG: Exception message: " + e.getMessage());
            return "Error parsing AI response: " + e.getMessage() + ". Check console for details.";
        }
    }
    
    /**
     * regex
     */
    private String cleanMarkdownFormatting(String text) {
        if (text == null) return "";
        
        text = text.replaceAll("\\*\\*(.+?)\\*\\*", "$1");
        text = text.replaceAll("__(.+?)__", "$1");

        text = text.replaceAll("\\*(.+?)\\*", "$1");
        text = text.replaceAll("_(.+?)_", "$1");
        
        text = text.replaceAll("~~(.+?)~~", "$1");
        
        text = text.replaceAll("`(.+?)`", "$1");

        text = text.replaceAll("(?<![\\w])\\*(?![\\w])", "");
        text = text.replaceAll("(?<![\\w])_(?![\\w])", "");
        
        return text;
    }

    private FoodCaloriePrediction parseFoodCaloriePrediction(String aiResponse, String foodName) {
        try {
            String[] lines = aiResponse.split("\n");
            double calories = 0;
            String serving = "per serving";
            String notes = "";
            
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("CALORIES:")) {
                    String calorieStr = line.replace("CALORIES:", "").trim();
                    calorieStr = calorieStr.replaceAll("[^0-9.]", "");
                    if (!calorieStr.isEmpty()) {
                        calories = Double.parseDouble(calorieStr);
                    }
                } else if (line.startsWith("SERVING:")) {
                    serving = line.replace("SERVING:", "").trim();
                } else if (line.startsWith("NOTES:")) {
                    notes = line.replace("NOTES:", "").trim();
                }
            }
            
            return new FoodCaloriePrediction(foodName, calories, serving, notes, true);
        } catch (Exception e) {
            return new FoodCaloriePrediction(foodName, 0, "unknown", aiResponse, false);
        }
    }

    /**
     * get BMI
     */
    private String getBMICategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25) return "Normal";
        if (bmi < 30) return "Overweight";
        return "Obese";
    }

    public static class FoodCaloriePrediction {
        private final String foodName;
        private final double calories;
        private final String servingSize;
        private final String notes;
        private final boolean success;

        public FoodCaloriePrediction(String foodName, double calories, String servingSize, String notes, boolean success) {
            this.foodName = foodName;
            this.calories = calories;
            this.servingSize = servingSize;
            this.notes = notes;
            this.success = success;
        }

        public String getFoodName() { return foodName; }
        public double getCalories() { return calories; }
        public String getServingSize() { return servingSize; }
        public String getNotes() { return notes; }
        public boolean isSuccess() { return success; }

        public String toFormattedString() {
            if (!success) {
                return "❌ Prediction Failed\n\n" + notes;
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("🍎 Calorie Prediction for: ").append(foodName).append("\n\n");
            sb.append(String.format("📊 Calories: %.0f kcal\n", calories));
            sb.append("📏 Serving Size: ").append(servingSize).append("\n");
            if (!notes.isEmpty()) {
                sb.append("\n💡 Notes: ").append(notes);
            }
            sb.append("\n\nThis is an AI estimate. Actual values may vary.");
            
            return sb.toString();
        }
    }
}
