package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import proxivity.dao.ScheduleDAO;
import proxivity.models.ScheduleItem;
import proxivity.utils.SessionManager;
import proxivity.MainApp;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ResourceBundle;

public class TodoController implements Initializable {
    
    @FXML private TextField txtJudul;
    @FXML private TextArea txtDeskripsi;
    @FXML private DatePicker dpDate;
    @FXML private TextField txtStartTime;
    @FXML private TextField txtEndTime;
    @FXML private ComboBox<String> cbPrioritas;
    @FXML private Button btnCreate;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnToggleStatus;
    @FXML private TableView<ScheduleItem> tblSchedule;
    @FXML private TableColumn<ScheduleItem, String> colJudul;
    @FXML private TableColumn<ScheduleItem, LocalDateTime> colWaktuMulai;
    @FXML private TableColumn<ScheduleItem, LocalDateTime> colWaktuSelesai;
    @FXML private TableColumn<ScheduleItem, String> colStatus;
    @FXML private DatePicker dpFilterDate;
    @FXML private CheckBox chkShowCompleted;
    
    private int userId;
    private ScheduleItem selectedItem;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        
        // Setup priority combo box
        cbPrioritas.getItems().addAll("Low", "Medium", "High");
        cbPrioritas.setValue("Medium");
        
        // Setup table columns
        colJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colWaktuMulai.setCellValueFactory(new PropertyValueFactory<>("waktuMulai"));
        colWaktuSelesai.setCellValueFactory(new PropertyValueFactory<>("waktuSelesai"));
        colStatus.setCellValueFactory(cellData -> {
            String status = cellData.getValue().getStatus() == 1 ? "Completed" : "Pending";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        
        // Load data
        loadSchedule();
        
        // Table selection listener
        tblSchedule.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    selectedItem = newSelection;
                    fillFormWithSelected();
                }
            }
        );
        
        // Filter date listener
        dpFilterDate.setOnAction(e -> loadSchedule());
        chkShowCompleted.setOnAction(e -> loadSchedule());
    }
    
    @FXML
    private void handleCreate() {
        try {
            String judul = txtJudul.getText();
            String deskripsi = txtDeskripsi.getText();
            LocalDate date = dpDate.getValue();
            LocalTime startTime = LocalTime.parse(txtStartTime.getText());
            LocalTime endTime = txtEndTime.getText().isEmpty() ? null : LocalTime.parse(txtEndTime.getText());
            
            if (judul.isEmpty() || date == null) {
                showAlert("Error", "Please fill in title and date");
                return;
            }
            
            LocalDateTime waktuMulai = LocalDateTime.of(date, startTime);
            LocalDateTime waktuSelesai = endTime != null ? LocalDateTime.of(date, endTime) : null;
            int prioritas = cbPrioritas.getSelectionModel().getSelectedIndex() + 1;
            
            if (ScheduleDAO.createScheduleItem(userId, judul, deskripsi, 
                                              waktuMulai, waktuSelesai, prioritas)) {
                showAlert("Success", "Schedule item created successfully");
                clearForm();
                loadSchedule();
            } else {
                showAlert("Error", "Failed to create schedule item");
            }
        } catch (Exception e) {
            showAlert("Error", "Invalid input: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleUpdate() {
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to update");
            return;
        }
        
        try {
            String judul = txtJudul.getText();
            String deskripsi = txtDeskripsi.getText();
            LocalDate date = dpDate.getValue();
            LocalTime startTime = LocalTime.parse(txtStartTime.getText());
            LocalTime endTime = txtEndTime.getText().isEmpty() ? null : LocalTime.parse(txtEndTime.getText());
            
            LocalDateTime waktuMulai = LocalDateTime.of(date, startTime);
            LocalDateTime waktuSelesai = endTime != null ? LocalDateTime.of(date, endTime) : null;
            int prioritas = cbPrioritas.getSelectionModel().getSelectedIndex() + 1;
            
            if (ScheduleDAO.updateScheduleItem(selectedItem.getId(), judul, deskripsi,
                                              waktuMulai, waktuSelesai, prioritas)) {
                showAlert("Success", "Schedule item updated successfully");
                clearForm();
                loadSchedule();
            } else {
                showAlert("Error", "Failed to update schedule item");
            }
        } catch (Exception e) {
            showAlert("Error", "Invalid input: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDelete() {
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to delete");
            return;
        }
        
        if (ScheduleDAO.deleteScheduleItem(selectedItem.getId())) {
            showAlert("Success", "Schedule item deleted successfully");
            clearForm();
            loadSchedule();
        } else {
            showAlert("Error", "Failed to delete schedule item");
        }
    }
    
    @FXML
    private void handleToggleStatus() {
        if (selectedItem == null) {
            showAlert("Error", "Please select an item");
            return;
        }
        
        if (ScheduleDAO.toggleStatus(selectedItem.getId())) {
            loadSchedule();
        } else {
            showAlert("Error", "Failed to toggle status");
        }
    }
    
    private void loadSchedule() {
        tblSchedule.getItems().clear();
        
        if (dpFilterDate.getValue() != null) {
            // Load by specific date
            tblSchedule.getItems().addAll(
                ScheduleDAO.getScheduleByDate(userId, dpFilterDate.getValue())
            );
        } else if (!chkShowCompleted.isSelected()) {
            // Load only pending items
            tblSchedule.getItems().addAll(ScheduleDAO.getPendingItems(userId));
        } else {
            // Load all items
            tblSchedule.getItems().addAll(ScheduleDAO.getAllSchedule(userId));
        }
    }
    
    private void fillFormWithSelected() {
        txtJudul.setText(selectedItem.getJudul());
        txtDeskripsi.setText(selectedItem.getDeskripsi());
        dpDate.setValue(selectedItem.getWaktuMulai().toLocalDate());
        txtStartTime.setText(selectedItem.getWaktuMulai().toLocalTime().toString());
        if (selectedItem.getWaktuSelesai() != null) {
            txtEndTime.setText(selectedItem.getWaktuSelesai().toLocalTime().toString());
        }
        cbPrioritas.getSelectionModel().select(selectedItem.getPrioritas() - 1);
    }
    
    private void clearForm() {
        txtJudul.clear();
        txtDeskripsi.clear();
        dpDate.setValue(null);
        txtStartTime.clear();
        txtEndTime.clear();
        cbPrioritas.setValue("Medium");
        selectedItem = null;
        tblSchedule.getSelectionModel().clearSelection();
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
