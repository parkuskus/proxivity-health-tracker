package proxivity.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.*;
import proxivity.models.UserProfile;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;

import java.time.LocalDate;

public class ChatbotController {

    // Sidebar
    @FXML private VBox sidebar;

    // Stats Cards
    @FXML private Label lblCaloriesToday;
    @FXML private Label lblBMI;
    @FXML private Label lblActivitiesToday;
    @FXML private Label lblTargetProgress;

    // Chat Elements
    @FXML private Label lblChatStatus;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesContainer;
    @FXML private TextField txtUserInput;
    @FXML private Button btnSend;
    @FXML private HBox loadingIndicator;

    private int currentUserId;

    @FXML
    public void initialize() {
        currentUserId = SessionManager.getCurrentUserId();
        
        if (currentUserId == -1) {
            MainApp.setRoot("LoginView");
            return;
        }

        // Setup sidebar
        SidebarHelper.highlightActive(sidebar, SidebarHelper.SidebarItem.CHATBOT);
        SidebarHelper.bindNavigation(
                sidebar,
                this::goToDashboard,
                this::goToProfile,
                this::goToCalories,
                this::goToActivities,
                this::goToTarget,
                this::goToReports,
                this::goToTodo,
                this::handleLogout,
                this::goToChatbot);

        // Load user stats
        loadUserStats();

        // Auto-scroll chat to bottom
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
        });
    }

    private void goToChatbot() {
        // Already on chatbot page
    }

    private void loadUserStats() {
        LocalDate today = LocalDate.now();

        // Load calories consumed today
        double caloriesIn = DashboardDAO.getTotalCaloriesIn(currentUserId, today);
        lblCaloriesToday.setText(String.format("%.0f kcal", caloriesIn));

        // Load BMI
        UserProfile profile = ProfileDAO.getProfileByUserId(currentUserId);
        if (profile != null && profile.getTinggi() > 0 && profile.getBerat() > 0) {
            double heightM = profile.getTinggi() / 100.0;
            double bmi = profile.getBerat() / (heightM * heightM);
            lblBMI.setText(String.format("%.1f", bmi));
        } else {
            lblBMI.setText("N/A");
        }

        // Load activities burned today
        double caloriesOut = DashboardDAO.getTotalCaloriesOut(currentUserId, today);
        lblActivitiesToday.setText(String.format("%.0f kcal", caloriesOut));

        // Load target progress
        int target = DashboardDAO.getCalorieTarget(currentUserId);
        if (target > 0) {
            double progress = (caloriesIn / target) * 100;
            lblTargetProgress.setText(String.format("%.1f%%", progress));
        } else {
            lblTargetProgress.setText("No target");
        }
    }

    @FXML
    private void handleSendMessage() {
        String userMessage = txtUserInput.getText().trim();
        if (userMessage.isEmpty()) {
            return;
        }

        // Add user message to chat
        addUserMessage(userMessage);
        txtUserInput.clear();

        // Show loading
        showLoading(true);
        lblChatStatus.setText("AI is thinking...");

        // Simulate AI response (replace with actual Gemini API call)
        new Thread(() -> {
            try {
                Thread.sleep(1500); // Simulate API delay
                
                String aiResponse = generateAIResponse(userMessage);
                
                Platform.runLater(() -> {
                    addBotMessage(aiResponse);
                    showLoading(false);
                    lblChatStatus.setText("Ready to help");
                    scrollToBottom();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    addBotMessage("Sorry, I encountered an error. Please try again.");
                    showLoading(false);
                    lblChatStatus.setText("Ready to help");
                });
            }
        }).start();
    }

    private String generateAIResponse(String userMessage) {
        // TODO: Replace with actual Gemini API integration
        String msg = userMessage.toLowerCase();

        // Check for calorie prediction requests
        if (msg.contains("predict") || msg.contains("kalori") || msg.contains("calories")) {
            return "🍎 Food Calorie Prediction\n\nI can help predict calories! Please specify the food item.\n\nExample: 'Predict calories for nasi goreng' or 'How many calories in chicken breast?'\n\n(Note: AI prediction feature will be integrated with Gemini API)";
        }

        // Check for progress requests
        if (msg.contains("progress") || msg.contains("how am i") || msg.contains("stats")) {
            return generateProgressResponse();
        }

        // Check for tips
        if (msg.contains("tip") || msg.contains("advice") || msg.contains("suggest")) {
            return "💡 Health Tips\n\n• Stay hydrated - drink at least 8 glasses of water daily\n• Aim for 7-9 hours of sleep\n• Include protein in every meal for satiety\n• Track your meals consistently for better results\n• Exercise at least 150 minutes per week\n\nWould you like personalized advice based on your current progress?";
        }

        // Default response
        return "I understand you're asking about: '" + userMessage + "'\n\nI can help you with:\n• Your daily progress and statistics\n• Food calorie predictions\n• Health tips and recommendations\n\nTry asking something specific!";
    }

    private String generateProgressResponse() {
        LocalDate today = LocalDate.now();
        double caloriesIn = DashboardDAO.getTotalCaloriesIn(currentUserId, today);
        double caloriesOut = DashboardDAO.getTotalCaloriesOut(currentUserId, today);
        int target = DashboardDAO.getCalorieTarget(currentUserId);
        double netCalories = caloriesIn - caloriesOut;

        UserProfile profile = ProfileDAO.getProfileByUserId(currentUserId);
        String bmiStatus = "N/A";
        if (profile != null && profile.getTinggi() > 0 && profile.getBerat() > 0) {
            double heightM = profile.getTinggi() / 100.0;
            double bmi = profile.getBerat() / (heightM * heightM);
            bmiStatus = String.format("%.1f", bmi);
            if (bmi < 18.5) bmiStatus += " (Underweight)";
            else if (bmi < 25) bmiStatus += " (Normal)";
            else if (bmi < 30) bmiStatus += " (Overweight)";
            else bmiStatus += " (Obese)";
        }

        StringBuilder response = new StringBuilder();
        response.append("📊 Your Progress Today\n\n");
        response.append(String.format("🍎 Calories Consumed: %.0f kcal\n", caloriesIn));
        response.append(String.format("⚡ Calories Burned: %.0f kcal\n", caloriesOut));
        response.append(String.format("📉 Net Calories: %.0f kcal\n", netCalories));
        
        if (target > 0) {
            double progress = (caloriesIn / target) * 100;
            response.append(String.format("🎯 Target: %.0f kcal (%.1f%% reached)\n", target, progress));
            
            if (progress < 50) {
                response.append("\n💡 You're doing well! Keep it up to reach your target.");
            } else if (progress < 100) {
                response.append("\n💡 Great progress! You're on track.");
            } else {
                response.append("\n⚠️ You've exceeded your target. Consider lighter meals or more activities.");
            }
        }
        
        response.append(String.format("\n⚖️ BMI: %s", bmiStatus));

        return response.toString();
    }

    private void addUserMessage(String message) {
        VBox messageBox = new VBox(8);
        messageBox.getStyleClass().add("message-user");

        HBox container = new HBox(8);
        container.setAlignment(Pos.TOP_RIGHT);

        VBox contentBox = new VBox(4);
        contentBox.setAlignment(Pos.TOP_RIGHT);

        Label sender = new Label("You");
        sender.getStyleClass().add("message-sender");

        Label text = new Label(message);
        text.setWrapText(true);
        text.getStyleClass().add("message-text");
        text.setMaxWidth(600);

        contentBox.getChildren().addAll(sender, text);

        StackPane avatar = new StackPane();
        avatar.getStyleClass().addAll("message-avatar", "message-avatar-user");
        Label avatarIcon = new Label("👤");
        avatarIcon.setStyle("-fx-font-size: 18;");
        avatar.getChildren().add(avatarIcon);

        container.getChildren().addAll(contentBox, avatar);
        messageBox.getChildren().add(container);

        chatMessagesContainer.getChildren().add(messageBox);
        scrollToBottom();
    }

    private void addBotMessage(String message) {
        VBox messageBox = new VBox(8);
        messageBox.getStyleClass().add("message-bot");

        HBox container = new HBox(8);
        container.setAlignment(Pos.TOP_LEFT);

        StackPane avatar = new StackPane();
        avatar.getStyleClass().addAll("message-avatar", "message-avatar-bot");
        Label avatarIcon = new Label("🤖");
        avatarIcon.setStyle("-fx-font-size: 18;");
        avatar.getChildren().add(avatarIcon);

        VBox contentBox = new VBox(4);

        Label sender = new Label("AI Assistant");
        sender.getStyleClass().add("message-sender");

        Label text = new Label(message);
        text.setWrapText(true);
        text.getStyleClass().add("message-text");
        text.setMaxWidth(600);

        contentBox.getChildren().addAll(sender, text);
        container.getChildren().addAll(avatar, contentBox);
        messageBox.getChildren().add(container);

        chatMessagesContainer.getChildren().add(messageBox);
        scrollToBottom();
    }

    private void showLoading(boolean show) {
        loadingIndicator.setVisible(show);
        loadingIndicator.setManaged(show);
        btnSend.setDisable(show);
        txtUserInput.setDisable(show);
    }

    private void scrollToBottom() {
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
        });
    }

    @FXML
    private void handleClearChat() {
        // Keep only the welcome message (first child)
        if (chatMessagesContainer.getChildren().size() > 1) {
            chatMessagesContainer.getChildren().remove(1, chatMessagesContainer.getChildren().size());
        }
        addBotMessage("Chat cleared! How can I help you?");
    }

    @FXML
    private void handleQuickProgress() {
        txtUserInput.setText("How am I doing today?");
        handleSendMessage();
    }

    @FXML
    private void handleQuickPredict() {
        txtUserInput.setText("Predict calories for ");
        txtUserInput.requestFocus();
        txtUserInput.positionCaret(txtUserInput.getText().length());
    }

    @FXML
    private void handleQuickTips() {
        txtUserInput.setText("Give me health tips");
        handleSendMessage();
    }

    // Navigation methods
    private void goToDashboard() {
        try { MainApp.setRoot("Dashboard"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void goToProfile() {
        try { MainApp.setRoot("ProfileView"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void goToCalories() {
        try { MainApp.setRoot("CaloriesView"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void goToActivities() {
        try { MainApp.setRoot("ActivitiesView"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void goToTarget() {
        try { MainApp.setRoot("TargetView"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void goToReports() {
        try { MainApp.setRoot("ReportsView"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void goToTodo() {
        try { MainApp.setRoot("TodoView"); } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleLogout() {
      SessionManager.logout();
        try { MainApp.setRoot("LoginView"); } catch (Exception e) { e.printStackTrace(); }
    }
}
