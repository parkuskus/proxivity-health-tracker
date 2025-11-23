package proxivity.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.ScheduleDAO;
import proxivity.models.ScheduleItem;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;

public class TodoController implements Initializable {
    
    // Calendar components
    @FXML private Label lblCalendarMonth;
    @FXML private GridPane calendarGrid;
    @FXML private VBox calendarView;
    @FXML private VBox sidebar;
    
    // Add Task form
    @FXML private TextField txtJudul;
    @FXML private Label lblSelectedDate;
    @FXML private Label lblTaskCount;
    
    // Scheduled Tasks section
    @FXML private Label lblScheduledTitle;
    @FXML private Label lblScheduledCount;
    @FXML private VBox tasksList;
    
    // All Upcoming Tasks section
    @FXML private Label lblUpcomingCount;
    @FXML private VBox allTasksList;
    
    private int userId;
    private LocalDate selectedDate;
    private YearMonth currentMonth;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        if (userId == -1) {
            MainApp.setRoot("LoginView");
            return;
        }
        SidebarHelper.highlightActive(sidebar, SidebarItem.TODO);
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
        selectedDate = LocalDate.now();
        currentMonth = YearMonth.now();
        
        // Initialize calendar
        updateCalendar();
        updateSelectedDateLabel();
        
        // Load tasks
        loadTasks();
    }
    
    private void updateCalendar() {
        calendarGrid.getChildren().clear();
        lblCalendarMonth.setText(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        
        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday = 0
        int daysInMonth = currentMonth.lengthOfMonth();
        
        int row = 0;
        int col = dayOfWeek;
        
        for (int day = 1; day <= daysInMonth; day++) {
            final LocalDate date = currentMonth.atDay(day);
            Label dayLabel = new Label(String.valueOf(day));
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setPrefWidth(40);
            dayLabel.setPrefHeight(40);
            dayLabel.getStyleClass().add("calendar-date");
            
            // Highlight selected date
            if (date.equals(selectedDate)) {
                dayLabel.getStyleClass().add("calendar-date-selected");
            }
            
            // Highlight today
            if (date.equals(LocalDate.now())) {
                dayLabel.getStyleClass().add("calendar-date-today");
            }
            
            // Click handler
            dayLabel.setOnMouseClicked(e -> {
                selectedDate = date;
                updateCalendar();
                updateSelectedDateLabel();
                loadTasks();
            });
            
            calendarGrid.add(dayLabel, col, row);
            
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }
    
    private void updateSelectedDateLabel() {
        lblSelectedDate.setText("Selected: " + selectedDate.toString());
    }
    
    @FXML
    private void handlePrevMonth() {
        currentMonth = currentMonth.minusMonths(1);
        updateCalendar();
    }
    
    @FXML
    private void handleNextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        updateCalendar();
    }
    
    @FXML
    private void handleDateSelect() {
        // Already handled by calendar click
    }
    
    @FXML
    private void handleCreate() {
        String judul = txtJudul.getText().trim();
        if (judul.isEmpty()) {
            showAlert("Error", "Please enter a task description");
            return;
        }
        
        // Create task at 09:00 by default
        LocalDateTime waktuMulai = LocalDateTime.of(selectedDate, LocalTime.of(9, 0));
        LocalDateTime waktuSelesai = waktuMulai.plusHours(1); // 1 hour duration
        
        if (ScheduleDAO.createScheduleItem(userId, judul, "", waktuMulai, waktuSelesai, 2)) {
            showAlert("Success", "Task created successfully");
            txtJudul.clear();
            loadTasks();
        } else {
            showAlert("Error", "Failed to create task");
        }
    }
    
    private void loadTasks() {
        // Load tasks for selected date
        List<ScheduleItem> scheduledTasks = ScheduleDAO.getScheduleByDate(userId, selectedDate);
        lblScheduledTitle.setText("Scheduled Tasks - " + selectedDate.toString());
        lblScheduledCount.setText(scheduledTasks.size() + " task" + (scheduledTasks.size() != 1 ? "s" : "") + " for this day");
        lblTaskCount.setText(String.valueOf(scheduledTasks.size()));
        
        // Clear and populate scheduled tasks list
        tasksList.getChildren().clear();
        for (ScheduleItem item : scheduledTasks) {
            tasksList.getChildren().add(createTaskCard(item, true));
        }
        
        // Load all upcoming tasks
        List<ScheduleItem> allTasks = ScheduleDAO.getPendingItems(userId);
        lblUpcomingCount.setText(allTasks.size() + " total task" + (allTasks.size() != 1 ? "s" : ""));
        
        // Clear and populate all tasks list
        allTasksList.getChildren().clear();
        for (ScheduleItem item : allTasks) {
            allTasksList.getChildren().add(createTaskCard(item, false));
        }
    }
    
    private HBox createTaskCard(ScheduleItem item, boolean showCheckbox) {
        HBox card = new HBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("task-item-card");
        
        // Checkbox (circle icon)
        if (showCheckbox) {
            Label checkbox = new Label("○");
            checkbox.setStyle("-fx-font-size: 20; -fx-text-fill: #4169E1;");
            checkbox.getStyleClass().add("task-checkbox");
            checkbox.setOnMouseClicked(e -> {
                ScheduleDAO.toggleStatus(item.getId());
                loadTasks();
            });
            card.getChildren().add(checkbox);
        } else {
            Label checkboxAlt = new Label(item.getStatus() == 1 ? "✓" : "○");
            checkboxAlt.setStyle("-fx-font-size: 18; -fx-text-fill: " + 
                                (item.getStatus() == 1 ? "#10B981" : "#4169E1") + ";");
            checkboxAlt.setOnMouseClicked(e -> {
                ScheduleDAO.toggleStatus(item.getId());
                loadTasks();
            });
            card.getChildren().add(checkboxAlt);
        }
        
        // Task info
        VBox info = new VBox(4);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);
        
        Label title = new Label(item.getJudul());
        title.getStyleClass().add("task-item-title");
        
        Label date = new Label(item.getWaktuMulai().toLocalDate().toString());
        date.getStyleClass().add("task-item-date");
        
        info.getChildren().addAll(title, date);
        card.getChildren().add(info);
        
        // Delete button
        Label deleteBtn = new Label("🗑");
        deleteBtn.getStyleClass().add("task-delete-icon");
        deleteBtn.setOnMouseClicked(e -> {
            if (ScheduleDAO.deleteScheduleItem(item.getId())) {
                loadTasks();
            }
        });
        card.getChildren().add(deleteBtn);
        
        return card;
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
