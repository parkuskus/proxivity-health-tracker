package proxivity.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.DashboardDAO;
import proxivity.dao.TargetDAO;
import proxivity.models.CalorieTarget;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;
import proxivity.utils.UIEventBus;

public class TargetController implements Initializable {
    
    // Form fields
    @FXML private TextField txtTargetKcal;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private Button btnCreateTarget;
    @FXML private Button btnUpdateTarget;
    @FXML private Button btnDeleteTarget;
    
    // Table
    @FXML private TableView<CalorieTarget> tblTargets;
    @FXML private TableColumn<CalorieTarget, Double> colTargetKcal;
    @FXML private TableColumn<CalorieTarget, LocalDate> colStartDate;
    @FXML private TableColumn<CalorieTarget, LocalDate> colEndDate;
    
    // Display labels
    @FXML private Label lblCurrentTarget;
    @FXML private javafx.scene.control.ProgressIndicator progressTarget;
    @FXML private Label lblProgress;
    @FXML private Label lblTargetValue;
    @FXML private Label lblConsumedValue;
    @FXML private Label lblCaloriesConsumed;
    @FXML private Label lblCaloriesBurned;
    @FXML private Label lblNetCalories;
    @FXML private Label lblGoalSubtitle;
    
    // Today's Summary fields
    @FXML private Label lblSummaryConsumed;
    @FXML private Label lblSummaryPercentage;
    @FXML private ProgressBar progressSummaryBar;
    @FXML private Label lblSummaryBurned;
    @FXML private Label lblSummaryNet;
    @FXML private Label lblSummaryRemaining;
    @FXML private Label lblSummaryStatus;
    @FXML private VBox sidebar;
    
    private int userId;
    private CalorieTarget selectedTarget;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        if (userId == -1) {
            MainApp.setRoot("LoginView");
            return;
        }
        SidebarHelper.highlightActive(sidebar, SidebarItem.TARGET);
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

        // Safely setup table columns only if they exist in the FXML
        try {
            if (colTargetKcal != null && colStartDate != null && colEndDate != null) {
                colTargetKcal.setCellValueFactory(new PropertyValueFactory<>("targetKcal"));
                colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
                colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
            }

            // Load data if the table or labels exist
            if (tblTargets != null) loadTargets();
            updateCurrentTargetDisplay();

            // Subscribe to calorie entry updates so the Target view stays in sync
            UIEventBus.register(topic -> {
                if ("calories_changed".equals(topic) 
                    || "entries_updated".equals(topic)
                    || "target_changed".equals(topic)) {
                    Platform.runLater(this::updateCurrentTargetDisplay);
                }
            });

            // Table selection listener (only if table exists)
            if (tblTargets != null) {
                tblTargets.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSelection, newSelection) -> {
                        if (newSelection != null) {
                            selectedTarget = newSelection;
                            if (txtTargetKcal != null) txtTargetKcal.setText(String.valueOf(newSelection.getTargetKcal()));
                            if (dpStartDate != null) dpStartDate.setValue(newSelection.getStartDate());
                            if (dpEndDate != null) dpEndDate.setValue(newSelection.getEndDate());
                        }
                    }
                );
            }
        } catch (Exception e) {
            System.out.println("WARN: partial TargetView initialization - some UI components missing or changed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCreateTarget() {
        try {
            double targetKcal = Double.parseDouble(txtTargetKcal.getText());
            LocalDate startDate = LocalDate.now(); // Auto-set to today
            LocalDate endDate = null; // No end date by default
            
            if (TargetDAO.createTarget(userId, targetKcal, startDate, endDate)) {
                showAlert("Success", "Target created successfully");
                clearForm();
                loadTargets();
                updateCurrentTargetDisplay();
                UIEventBus.publish("target_changed");
            } else {
                showAlert("Error", "Failed to create target");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid calorie value");
        }
    }
    
    @FXML
    private void handleUpdateTarget() {
        if (selectedTarget == null) {
            showAlert("Error", "Please select a target to update");
            return;
        }
        
        try {
            double targetKcal = Double.parseDouble(txtTargetKcal.getText());
            LocalDate endDate = dpEndDate.getValue();
            
            if (TargetDAO.updateTarget(selectedTarget.getId(), userId, targetKcal, endDate)) {
                showAlert("Success", "Target updated successfully");
                clearForm();
                loadTargets();
                updateCurrentTargetDisplay();
                UIEventBus.publish("target_changed");
            } else {
                showAlert("Error", "Failed to update target");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid calorie value");
        }
    }
    
    @FXML
    private void handleDeleteTarget() {
        if (selectedTarget == null) {
            showAlert("Error", "Please select a target to delete");
            return;
        }
        
        if (TargetDAO.deleteTarget(selectedTarget.getId(), userId)) {
            showAlert("Success", "Target deleted successfully");
            clearForm();
            loadTargets();
            updateCurrentTargetDisplay();
            UIEventBus.publish("target_changed");
        } else {
            showAlert("Error", "Failed to delete target");
        }
    }
    
    private void loadTargets() {
        if (tblTargets == null) return;
        tblTargets.getItems().clear();
        tblTargets.getItems().addAll(TargetDAO.getAllTargets(userId));
    }
    
    // KEEP ONLY THIS VERSION - Enhanced with all stats
    private void updateCurrentTargetDisplay() {
        CalorieTarget current = TargetDAO.getActiveTarget(userId, LocalDate.now());
        double caloriesIn = DashboardDAO.getTotalCaloriesIn(userId, LocalDate.now());
        double caloriesOut = DashboardDAO.getTotalCaloriesOut(userId, LocalDate.now());
        double netCalories = caloriesIn - caloriesOut;
        double targetKcal = current != null ? current.getTargetKcal() : 0;
        double progress = targetKcal > 0 ? (caloriesIn / targetKcal) * 100.0 : 0;
        
        if (current != null) {
            double remaining = targetKcal - caloriesIn;
            
            lblCurrentTarget.setText(String.format("%.0f kcal", targetKcal));
            lblTargetValue.setText(String.format("%.0f kcal", targetKcal));
            lblProgress.setText(String.format("%.0f%%", progress));
            progressTarget.setProgress(progress / 100.0);
            if (lblGoalSubtitle != null) {
                lblGoalSubtitle.setText(String.format("of %.0f kcal target", targetKcal));
            }
            
            lblConsumedValue.setText(String.format("%.0f kcal", caloriesIn));
            lblCaloriesConsumed.setText(String.format("%.0f kcal", caloriesIn));
            lblCaloriesBurned.setText(String.format("%.0f kcal", caloriesOut));
            lblNetCalories.setText(String.format("%.0f kcal", netCalories));
            
            // Bottom section - Today's Summary
            if (lblSummaryConsumed != null) lblSummaryConsumed.setText(String.format("%.0f kcal", caloriesIn));
            if (lblSummaryPercentage != null) lblSummaryPercentage.setText(String.format("%.1f%%", progress));
            if (progressSummaryBar != null) progressSummaryBar.setProgress(progress / 100.0);
            if (lblSummaryBurned != null) lblSummaryBurned.setText(String.format("%.0f kcal", caloriesOut));
            if (lblSummaryNet != null) lblSummaryNet.setText(String.format("%.0f kcal", netCalories));
            if (lblSummaryRemaining != null) lblSummaryRemaining.setText(String.format("%.0f kcal", remaining > 0 ? remaining : 0));
            
            // Determine status
            String status;
            if (progress >= 90 && progress <= 110) {
                status = "On Track";
            } else if (progress > 110) {
                status = "Over Target";
            } else {
                status = "Below Target";
            }
            if (lblSummaryStatus != null) lblSummaryStatus.setText(status);
        } else {
            lblCurrentTarget.setText("No target set");
            lblProgress.setText("0%");
            progressTarget.setProgress(0);
            lblTargetValue.setText("0 kcal");
            lblConsumedValue.setText("0 kcal");
            lblCaloriesConsumed.setText("0 kcal");
            lblCaloriesBurned.setText("0 kcal");
            lblNetCalories.setText("0 kcal");
            if (lblGoalSubtitle != null) {
                lblGoalSubtitle.setText("Set a daily target to begin");
            }
        }
    }
    
    private void clearForm() {
        if (txtTargetKcal != null) txtTargetKcal.clear();
        if (dpStartDate != null) dpStartDate.setValue(null);
        if (dpEndDate != null) dpEndDate.setValue(null);
        selectedTarget = null;
        if (tblTargets != null) tblTargets.getSelectionModel().clearSelection();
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
