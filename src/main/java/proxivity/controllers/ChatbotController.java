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
import proxivity.services.GeminiService;
import proxivity.services.GeminiService.FoodCaloriePrediction;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;

import java.time.LocalDate;

public class ChatbotController {
    @FXML private VBox sidebar;
    @FXML private Label lblCaloriesToday;
    @FXML private Label lblBMI;
    @FXML private Label lblActivitiesToday;
    @FXML private Label lblTargetProgress;
    @FXML private Label lblChatStatus;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesContainer;
    @FXML private TextField txtUserInput;
    @FXML private Button btnSend;
    @FXML private HBox loadingIndicator;
    private GeminiService geminiService;
    private int currentUserId;
    @FXML
    public void initialize() {
        currentUserId = SessionManager.getCurrentUserId();
        geminiService = new GeminiService();
        setupSidebar();
        loadUserStats();
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
        });
    }

    private void setupSidebar() {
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
                null  
        );
    }

    private void loadUserStats() {
        LocalDate today = LocalDate.now();

        double caloriesIn = DashboardDAO.getTotalCaloriesIn(currentUserId, today);
        lblCaloriesToday.setText(String.format("%.0f kcal", caloriesIn));

        UserProfile profile = ProfileDAO.getProfileByUserId(currentUserId);
        if (profile != null && profile.getTinggi() > 0 && profile.getBerat() > 0) {
            double heightM = profile.getTinggi() / 100.0;
            double bmi = profile.getBerat() / (heightM * heightM);
            lblBMI.setText(String.format("%.1f", bmi));
        } else {
            lblBMI.setText("N/A");
        }

        double caloriesOut = DashboardDAO.getTotalCaloriesOut(currentUserId, today);
        lblActivitiesToday.setText(String.format("%.0f kcal", caloriesOut));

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

        addUserMessage(userMessage);
        txtUserInput.clear();

        showLoading(true);
        lblChatStatus.setText("AI is thinking...");

        new Thread(() -> {
            try {
                String aiResponse;

                if (isCaloriePredictionRequest(userMessage)) {
                    String foodName = extractFoodName(userMessage);
                    FoodCaloriePrediction prediction = geminiService.predictFoodCalories(foodName);
                    aiResponse = prediction.toFormattedString();
                } else {
                    aiResponse = geminiService.generateChatResponse(userMessage, currentUserId);
                }
                
                String finalResponse = aiResponse;
                Platform.runLater(() -> {
                    addBotMessage(finalResponse);
                    showLoading(false);
                    lblChatStatus.setText("Ready to help");
                    scrollToBottom();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    String errorMsg = "Sorry, I encountered an error:\n\n";
                    
                    // Extract meaningful error message
                    String errDetail = e.getMessage();
                    if (errDetail != null && !errDetail.isEmpty()) {
                        errorMsg += errDetail;
                    } else {
                        errorMsg += e.getClass().getSimpleName();
                    }
                    
                    errorMsg += "\n\nTips:";
                    errorMsg += "\n• Check your internet connection";
                    errorMsg += "\n• Verify your Gemini API key is valid";
                    errorMsg += "\n• Make sure API key has proper permissions";
                    
                    addBotMessage(errorMsg);
                    showLoading(false);
                    lblChatStatus.setText("Ready to help");
                });
            }
        }).start();
    }

    private boolean isCaloriePredictionRequest(String message) {
        String msg = message.toLowerCase();
        boolean hasPredict = msg.contains("predict") || msg.contains("kalori") || 
                           msg.contains("calories") || msg.contains("berapa kalori");
        
        boolean hasContext = msg.contains("for") || msg.contains("of") || 
                           msg.contains("untuk") || msg.contains("dari");
        
        return hasPredict && hasContext;
    }

    private String extractFoodName(String message) {
        String msg = message.toLowerCase();
        
        String[] patterns = {
            "predict calories for ",
            "calories for ",
            "kalori untuk ",
            "calories of ",
            "kalori dari ",
            "berapa kalori ",
            "predict "
        };
        
        for (String pattern : patterns) {
            int index = msg.indexOf(pattern);
            if (index != -1) {
                String foodName = message.substring(index + pattern.length()).trim();
                foodName = foodName.replaceAll("[?!.]*$", "").trim();
                return foodName;
            }
        }
        
        String[] afterWords = {"for", "of", "untuk", "dari"};
        for (String word : afterWords) {
            int index = msg.lastIndexOf(word);
            if (index != -1 && index + word.length() + 1 < message.length()) {
                return message.substring(index + word.length() + 1).trim();
            }
        }

        return message;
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
        if (chatMessagesContainer.getChildren().size() > 1) {
            chatMessagesContainer.getChildren().remove(1, chatMessagesContainer.getChildren().size());
        }
        addBotMessage("Chat cleared! How can I help you?");
    }

    @FXML
    private void handleQuickProgress() {
        txtUserInput.setText("How am I doing today?");
        Platform.runLater(this::handleSendMessage);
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
        Platform.runLater(this::handleSendMessage);
    }

    private void goToDashboard() {
        try {
            MainApp.setRoot("Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToProfile() {
        try {
            MainApp.setRoot("ProfileView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToCalories() {
        try {
            MainApp.setRoot("CaloriesView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToActivities() {
        try {
            MainApp.setRoot("ActivitiesView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToTarget() {
        try {
            MainApp.setRoot("TargetView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToReports() {
        try {
            MainApp.setRoot("ReportsView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToTodo() {
        try {
            MainApp.setRoot("TodoView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleLogout() {
        SessionManager.logout();
        try {
            MainApp.setRoot("LoginView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
