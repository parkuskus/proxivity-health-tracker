package proxivity.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.DashboardDAO;
import proxivity.dao.ProfileDAO;
import proxivity.models.ActivityEntry;
import proxivity.models.FoodEntry;
import proxivity.models.UserProfile;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;
import proxivity.utils.UIEventBus;

public class DashboardController implements Initializable {
    
    // Stats Cards Labels
    @FXML private Label lblCaloriesIn;
    @FXML private Label lblCaloriesInDesc;
    @FXML private Label lblCaloriesOut;
    @FXML private Label lblCaloriesOutDesc;
    @FXML private Label lblBMI;
    @FXML private Label lblBMICategory;
    @FXML private Label lblTargetProgress;
    @FXML private Label lblTargetDesc;
    
    // Chart
    @FXML private LineChart<String, Number> chartCaloriesTrend;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;
    @FXML private VBox sidebar;
    
    private int userId;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("=== Dashboard Initialize START ===");
        
        try {
            userId = SessionManager.getCurrentUserId();
            System.out.println("User ID: " + userId);
            
            if (userId == -1) {
                System.out.println("Not logged in, redirecting...");
                MainApp.setRoot("LoginView");
                return;
            }
            SidebarHelper.highlightActive(sidebar, SidebarItem.DASHBOARD);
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
            
            loadDashboardData();
            System.out.println("=== Dashboard Initialize SUCCESS ===");
            // Register for UI events (e.g., calorie entries changed)
            UIEventBus.register(topic -> {
                if ("calories_changed".equals(topic)
                    || "entries_updated".equals(topic)
                    || "activities_changed".equals(topic)
                    || "target_changed".equals(topic)) {
                    Platform.runLater(this::loadDashboardData);
                }
            });
            
        } catch (Exception e) {
            System.out.println("ERROR in Dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadDashboardData() {
        // Get user profile for BMI
        UserProfile profile = ProfileDAO.getProfileByUserId(userId);
        
        // Get today's date
        LocalDate today = LocalDate.now();
        
        // Get food entries (Calories In) - UC01
        List<FoodEntry> foodEntries = DashboardDAO.getTodayFoodEntries(userId);
        double totalCaloriesIn = foodEntries.stream()
                .mapToDouble(FoodEntry::getCalories)
                .sum();
        
        // Get activity entries (Calories Out) - UC03
        List<ActivityEntry> activityEntries = DashboardDAO.getTodayActivityEntries(userId);
        double totalCaloriesOut = activityEntries.stream()
                .mapToDouble(ActivityEntry::getCaloriesBurned)
                .sum();
        
        // Get calorie target - UC01
        int calorieTarget = DashboardDAO.getCalorieTarget(userId);
        double targetProgress = (totalCaloriesIn / calorieTarget) * 100;
        
        // Update Card 1: Calories In (Blue)
        lblCaloriesIn.setText(String.format("%.0f", totalCaloriesIn));
        lblCaloriesInDesc.setText("kcal consumed today");
        
        // Update Card 2: Calories Out (Orange)
        lblCaloriesOut.setText(String.format("%.0f", totalCaloriesOut));
        lblCaloriesOutDesc.setText("kcal burned today");
        
        // Update Card 3: BMI (Cyan) - UC02
        if (profile != null) {
            lblBMI.setText(String.format("%.1f", profile.getBmi()));
            lblBMICategory.setText(profile.getBmiCategory());
        } else {
            lblBMI.setText("N/A");
            lblBMICategory.setText("No profile data");
        }
        
        // Update Card 4: Target Progress (Yellow) - UC01
        lblTargetProgress.setText(String.format("%.1f%%", targetProgress));
        lblTargetDesc.setText("of " + calorieTarget + " kcal target");
        
        // Load Chart - Last 7 days trend
        loadChartData();
    }
    
    private void loadChartData() {
        XYChart.Series<String, Number> seriesIn = new XYChart.Series<>();
        seriesIn.setName("Calories In");
        
        XYChart.Series<String, Number> seriesOut = new XYChart.Series<>();
        seriesOut.setName("Calories Out");
        
        // Get last 7 days data
        LocalDate today = LocalDate.now();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dayName = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            
            // Get data for this date
            List<FoodEntry> foods = DashboardDAO.getFoodEntriesByDate(userId, date);
            List<ActivityEntry> activities = DashboardDAO.getActivityEntriesByDate(userId, date);
            
            double caloriesIn = foods.stream().mapToDouble(FoodEntry::getCalories).sum();
            double caloriesOut = activities.stream().mapToDouble(ActivityEntry::getCaloriesBurned).sum();
            
            seriesIn.getData().add(new XYChart.Data<>(dayName, caloriesIn));
            seriesOut.getData().add(new XYChart.Data<>(dayName, caloriesOut));
        }
        
        chartCaloriesTrend.getData().clear();
        chartCaloriesTrend.getData().addAll(seriesIn, seriesOut);
    }
    
    // ==========================================
    // NAVIGATION METHODS
    // ==========================================
    
    @FXML
    private void goToDashboard() {
        // Already on dashboard
    }
    
    @FXML
    private void goToProfile() {
        System.out.println("DEBUG: goToProfile() called");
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
    private void goToChatbot() {
        try {
            MainApp.setRoot("ChatbotView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleLogout() {
        SessionManager.logout();
        MainApp.setRoot("LoginView");
    }
}
