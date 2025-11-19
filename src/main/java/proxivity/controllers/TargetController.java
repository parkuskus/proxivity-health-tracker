package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import proxivity.MainApp;
import proxivity.dao.TargetDAO;
import proxivity.models.CalorieTarget;
import proxivity.utils.SessionManager;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class TargetController implements Initializable {
    
    @FXML private TextField txtTargetKcal;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private Button btnCreateTarget;
    @FXML private Button btnUpdateTarget;
    @FXML private Button btnDeleteTarget;
    @FXML private TableView<CalorieTarget> tblTargets;
    @FXML private TableColumn<CalorieTarget, Double> colTargetKcal;
    @FXML private TableColumn<CalorieTarget, LocalDate> colStartDate;
    @FXML private TableColumn<CalorieTarget, LocalDate> colEndDate;
    @FXML private Label lblCurrentTarget;
    @FXML private ProgressBar progressTarget;
    @FXML private Label lblProgress;
    
    private int userId;
    private CalorieTarget selectedTarget;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        
        // Setup table columns
        colTargetKcal.setCellValueFactory(new PropertyValueFactory<>("targetKcal"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        
        // Load data
        loadTargets();
        updateCurrentTargetDisplay();
        
        // Table selection listener
        tblTargets.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    selectedTarget = newSelection;
                    txtTargetKcal.setText(String.valueOf(newSelection.getTargetKcal()));
                    dpStartDate.setValue(newSelection.getStartDate());
                    dpEndDate.setValue(newSelection.getEndDate());
                }
            }
        );
    }
    
    @FXML
    private void handleCreateTarget() {
        try {
            double targetKcal = Double.parseDouble(txtTargetKcal.getText());
            LocalDate startDate = dpStartDate.getValue();
            LocalDate endDate = dpEndDate.getValue();
            
            if (startDate == null) {
                showAlert("Error", "Please select a start date");
                return;
            }
            
            if (TargetDAO.createTarget(userId, targetKcal, startDate, endDate)) {
                showAlert("Success", "Target created successfully");
                clearForm();
                loadTargets();
                updateCurrentTargetDisplay();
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
            
            if (TargetDAO.updateTarget(selectedTarget.getId(), targetKcal, endDate)) {
                showAlert("Success", "Target updated successfully");
                clearForm();
                loadTargets();
                updateCurrentTargetDisplay();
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
        
        if (TargetDAO.deleteTarget(selectedTarget.getId())) {
            showAlert("Success", "Target deleted successfully");
            clearForm();
            loadTargets();
            updateCurrentTargetDisplay();
        } else {
            showAlert("Error", "Failed to delete target");
        }
    }
    
    private void loadTargets() {
        tblTargets.getItems().clear();
        tblTargets.getItems().addAll(TargetDAO.getAllTargets(userId));
    }
    
    private void updateCurrentTargetDisplay() {
        CalorieTarget current = TargetDAO.getActiveTarget(userId, LocalDate.now());
        if (current != null) {
            lblCurrentTarget.setText(String.format("Current Target: %.0f kcal", 
                                                   current.getTargetKcal()));
            double progress = TargetDAO.getProgressPercentage(userId, LocalDate.now());
            progressTarget.setProgress(progress / 100.0);
            lblProgress.setText(String.format("%.1f%%", progress));
        } else {
            lblCurrentTarget.setText("No active target");
            progressTarget.setProgress(0);
            lblProgress.setText("0%");
        }
    }
    
    private void clearForm() {
        txtTargetKcal.clear();
        dpStartDate.setValue(null);
        dpEndDate.setValue(null);
        selectedTarget = null;
        tblTargets.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void goToDashboard() {
        MainApp.setRoot("DashboardView");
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
