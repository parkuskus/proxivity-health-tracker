package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import proxivity.dao.*;
import proxivity.models.*;
import proxivity.utils.SessionManager;
import proxivity.MainApp;

import java.net.URL;
import java.time.LocalDate;
import java.util.*;

public class DashboardController implements Initializable {
    
    @FXML private Label lblCaloriesIn;
    @FXML private Label lblCaloriesInDesc;
    @FXML private Label lblCaloriesOut;
    @FXML private Label lblCaloriesOutDesc;
    @FXML private Label lblBMI;
    @FXML private Label lblBMICategory;
    @FXML private Label lblTargetProgress;
    @FXML private Label lblTargetDesc;
    @FXML private LineChart<String, Number> chartCaloriesTrend;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;
    
    private int userId;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        
        if (userId == -1) {
            // Not logged in, redirect to login
            MainApp.setRoot("LoginView");
            return;
        }
        
        loadDashboardData();
    }
    
    private void loadDashboardData() {
        // Get user profile
        UserProfile profile = ProfileDAO.getProfileByUserId(userId);
        
        // Get today's food and activity entries
        List<FoodEntry> foodEntries = DashboardDAO.getTodayFoodEntries(userId);
        List<ActivityEntry> activityEntries = DashboardDAO.getTodayActivityEntries(userId);
        
        // Calculate totals
        double totalCaloriesIn = foodEntries.stream()
                .mapToDouble(FoodEntry::getCalories)
                .sum();
        
        double totalCaloriesOut = activityEntries.stream()
                .mapToDouble(ActivityEntry::getCaloriesBurned)
                .sum();
        
        int calorieTarget = DashboardDAO.getCalorieTarget(userId);
        double targetProgress = (totalCaloriesIn / calorieTarget) * 100;
        
        // Update UI - Card 1: Calories In
        lblCaloriesIn.setText(String.format("%.0f", totalCaloriesIn));
        lblCaloriesInDesc.setText("kcal consumed today");
        
        // Update UI - Card 2: Calories Out
        lblCaloriesOut.setText(String.format("%.0f", totalCaloriesOut));
        lblCaloriesOutDesc.setText("kcal burned today");
        
        // Update UI - Card 3: BMI
        if (profile != null) {
            lblBMI.setText(String.format("%.1f", profile.getBmi()));
            lblBMICategory.setText(profile.getBmiCategory());
        } else {
            lblBMI.setText("N/A");
            lblBMICategory.setText("No profile data");
        }
        
        // Update UI - Card 4: Target Progress
        lblTargetProgress.setText(String.format("%.1f%%", targetProgress));
        lblTargetDesc.setText("of " + calorieTarget + " kcal target");
        
        // Load chart data
        loadChartData();
    }
    
    private void loadChartData() {
        // Mock data for last 7 days (replace with real data from database)
        XYChart.Series<String, Number> seriesIn = new XYChart.Series<>();
        seriesIn.setName("Calories In");
        
        XYChart.Series<String, Number> seriesOut = new XYChart.Series<>();
        seriesOut.setName("Calories Out");
        
        // Sample data - last 7 days
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        double[] caloriesIn = {1850, 2100, 1920, 2050, 1880, 2200, 895};
        double[] caloriesOut = {450, 520, 380, 600, 420, 550, 700};
        
        for (int i = 0; i < days.length; i++) {
            seriesIn.getData().add(new XYChart.Data<>(days[i], caloriesIn[i]));
            seriesOut.getData().add(new XYChart.Data<>(days[i], caloriesOut[i]));
        }
        
        chartCaloriesTrend.getData().clear();
        chartCaloriesTrend.getData().addAll(seriesIn, seriesOut);
    }
    
    // Navigation methods
    @FXML
    private void goToDashboard() {
        // Already on dashboard
    }
    
    @FXML
    private void goToProfile() {
        MainApp.setRoot("ProfileView");
    }
    
    @FXML
    private void goToCalories() {
        MainApp.setRoot("CaloriesView");
    }
    
    @FXML
    private void goToActivities() {
        MainApp.setRoot("ActivitiesView");
    }
    
    @FXML
    private void goToTarget() {
        MainApp.setRoot("TargetView");
    }
    
    @FXML
    private void goToReports() {
        MainApp.setRoot("ReportsView");
    }
    
    @FXML
    private void goToTodo() {
        MainApp.setRoot("TodoView");
    }
    
    @FXML
    private void handleLogout() {
        SessionManager.logout();
        MainApp.setRoot("LoginView");
    }
}
