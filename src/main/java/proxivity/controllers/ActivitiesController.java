package proxivity.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.ActivitiesDAO;
import proxivity.models.ActivityEntry;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;
import proxivity.utils.UIEventBus;

public class ActivitiesController implements Initializable {
    
    // Form fields
    @FXML private ComboBox<String> cbActivityType;
    @FXML private TextField txtDuration;
    @FXML private Label lblCalculatedCalories;
    
    // Summary card labels
    @FXML private Label lblTotalCalories;
    @FXML private Label lblActivityCount;
    @FXML private Label lblTotalDuration;
    @FXML private Label lblAvgCalories;
    
    // Activity log section
    @FXML private Label lblLogCount;
    @FXML private TableView<ActivityEntry> tblActivities;
    @FXML private TableColumn<ActivityEntry, String> colActivity;
    @FXML private TableColumn<ActivityEntry, Double> colDuration;
    @FXML private TableColumn<ActivityEntry, Double> colCalories;
    @FXML private TableColumn<ActivityEntry, LocalDate> colDate;
    @FXML private TableColumn<ActivityEntry, Void> colAction;
    @FXML private Label lblTableTotal;
    @FXML private VBox sidebar;
    
    private int userId;
    private double calculatedCalories = 0;
    
    // Activity data: Name -> MET value mapping
    private static class Activity {
        String name;
        double metValue;
        
        Activity(String name, double metValue) {
            this.name = name;
            this.metValue = metValue;
        }
    }
    
    private static final Activity[] ACTIVITIES = {
        new Activity("Running", 8.0),
        new Activity("Cycling", 6.0),
        new Activity("Walking", 4.0),
        new Activity("Swimming", 7.0),
        new Activity("Yoga", 3.5),
        new Activity("Dancing", 5.0),
        new Activity("HIIT", 10.0),
        new Activity("Stretching", 2.5)
    };
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        if (userId == -1) {
            MainApp.setRoot("LoginView");
            return;
        }
        SidebarHelper.highlightActive(sidebar, SidebarItem.ACTIVITIES);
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
        
        // Initialize default activities in database
        ActivitiesDAO.initializeDefaultActivities();
        
        // Populate activity dropdown
        for (Activity activity : ACTIVITIES) {
            cbActivityType.getItems().add(activity.name);
        }
        
        // Setup table columns - USING YOUR MODEL FIELD NAMES
        colActivity.setCellValueFactory(new PropertyValueFactory<>("type"));
        colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
        colCalories.setCellValueFactory(new PropertyValueFactory<>("caloriesBurned"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        // Ensure the TableView picks up the shared food-log-table styles
        if (!tblActivities.getStyleClass().contains("food-log-table")) {
            tblActivities.getStyleClass().add("food-log-table");
        }

        // Make action column compact (matches Calories view)
        colAction.setPrefWidth(80);
        colAction.setMinWidth(80);
        colAction.setMaxWidth(80);
        colAction.setResizable(false);

        // Make columns fill available width like the Calories table
        tblActivities.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Style calories column: apply CSS class so it matches CaloriesView table styling
        colCalories.setCellFactory(col -> new TableCell<ActivityEntry, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("calorie-column");
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(String.format("%.0f", item));
                    // add style class used by calories.css
                    if (!getStyleClass().contains("calorie-column")) {
                        getStyleClass().add("calorie-column");
                    }
                }
            }
        });
        
        // Add delete button column
        colAction.setCellFactory(col -> new TableCell<ActivityEntry, Void>() {
            private final Button deleteBtn = new Button("🗑");
            
            {
                // Use CSS class from calories.css for consistent delete button styling
                deleteBtn.getStyleClass().add("delete-icon-button");
                deleteBtn.setOnAction(e -> {
                    ActivityEntry entry = getTableView().getItems().get(getIndex());
                    handleDeleteActivity(entry);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
        
        // Load data
        loadActivities();
    }
    
    @FXML
    private void handleCalculateCalories() {
        String activityName = cbActivityType.getValue();
        String durationStr = txtDuration.getText().trim();
        
        if (activityName == null || activityName.isEmpty()) {
            showAlert("Error", "Please select an activity type");
            return;
        }
        
        if (durationStr.isEmpty()) {
            showAlert("Error", "Please enter duration in minutes");
            return;
        }
        
        try {
            double duration = Double.parseDouble(durationStr);
            double met = getMETValue(activityName);
            
            // Assume average weight of 70kg for calculation
            // Calories = MET × weight(kg) × duration(hours)
            calculatedCalories = met * 70 * (duration / 60.0);
            
            lblCalculatedCalories.setText(String.format("Estimated: %.0f kcal", calculatedCalories));
            lblCalculatedCalories.setVisible(true);
            lblCalculatedCalories.setManaged(true);
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number for duration");
        }
    }
    
    @FXML
    private void handleAddActivity() {
        String activityName = cbActivityType.getValue();
        String durationStr = txtDuration.getText().trim();
        
        if (activityName == null || activityName.isEmpty()) {
            showAlert("Error", "Please select an activity type");
            return;
        }
        
        if (durationStr.isEmpty()) {
            showAlert("Error", "Please enter duration in minutes");
            return;
        }
        
        try {
            double duration = Double.parseDouble(durationStr);
            
            // Calculate calories if not already calculated
            if (calculatedCalories == 0) {
                double met = getMETValue(activityName);
                calculatedCalories = met * 70 * (duration / 60.0);
            }
            
            // Add to database using ActivitiesDAO
            if (ActivitiesDAO.addActivity(userId, activityName, duration, calculatedCalories)) {
                showAlert("Success", "Activity added successfully");
                clearForm();
                loadActivities();
                // Notify other views (Dashboard/Reports) to refresh
                UIEventBus.publish("entries_updated");
                UIEventBus.publish("activities_changed");
            } else {
                showAlert("Error", "Failed to add activity");
            }
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number for duration");
        }
    }
    
    private void handleDeleteActivity(ActivityEntry entry) {
        if (ActivitiesDAO.deleteActivity(entry.getId())) {
            loadActivities();
            UIEventBus.publish("entries_updated");
            UIEventBus.publish("activities_changed");
        } else {
            showAlert("Error", "Failed to delete activity");
        }
    }
    
    private void loadActivities() {
        List<ActivityEntry> activities = ActivitiesDAO.getTodayActivities(userId);
        tblActivities.getItems().setAll(activities);
        
        // Update summary statistics using DAO
        int count = ActivitiesDAO.getActivityCount(userId, LocalDate.now());
        double totalCalories = ActivitiesDAO.getTotalCaloriesBurned(userId, LocalDate.now());
        double totalDuration = ActivitiesDAO.getTotalDuration(userId, LocalDate.now());
        double avgCalories = count > 0 ? totalCalories / count : 0;
        
        lblActivityCount.setText(String.valueOf(count));
        lblTotalCalories.setText(String.format("%.0f", totalCalories));
        lblTotalDuration.setText(String.format("%.0f min", totalDuration));
        lblAvgCalories.setText(String.format("%.0f kcal", avgCalories));
        lblLogCount.setText(count + " activit" + (count == 1 ? "y" : "ies") + " logged");
        lblTableTotal.setText(String.format("%.0f kcal", totalCalories));
    }
    
    private double getMETValue(String activityName) {
        for (Activity activity : ACTIVITIES) {
            if (activity.name.equals(activityName)) {
                return activity.metValue;
            }
        }
        return 5.0; // default MET value
    }
    
    private void clearForm() {
        cbActivityType.setValue(null);
        txtDuration.clear();
        calculatedCalories = 0;
        lblCalculatedCalories.setVisible(false);
        lblCalculatedCalories.setManaged(false);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Navigation methods
    @FXML
    private void goToDashboard() {
        MainApp.setRoot("Dashboard");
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