package proxivity.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.CaloriesDAO;
import proxivity.dao.DashboardDAO;
import proxivity.models.CalorieEntry;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;
import proxivity.utils.UIEventBus;

public class CaloriesController implements Initializable {

    @FXML private TextField txtFoodName;
    @FXML private TextField txtCalories;
    @FXML private Button btnAddFood;
    @FXML private Label lblFormMessage;

    @FXML private Label lblTotalCalories;
    @FXML private Label lblEntries;
    @FXML private Label lblAverage;
    @FXML private Label lblStatus;
    @FXML private Label lblFoodLogSubtitle;
    @FXML private Label lblTotalFooter;

    @FXML private TableView<CalorieEntry> tableEntries;
    @FXML private TableColumn<CalorieEntry, String> colFoodName;
    @FXML private TableColumn<CalorieEntry, Number> colCalories;
    @FXML private TableColumn<CalorieEntry, String> colDate;
    @FXML private TableColumn<CalorieEntry, Void> colActions;
    @FXML private VBox sidebar;

    private final ObservableList<CalorieEntry> entries = FXCollections.observableArrayList();
    private final DateTimeFormatter tableDateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private int userId;
    private LocalDate currentDate = LocalDate.now();
    private int calorieTarget;
    private UIEventBus.Listener targetListener;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userId = SessionManager.getCurrentUserId();
        if (userId == -1) {
            MainApp.setRoot("LoginView");
            return;
        }
        SidebarHelper.highlightActive(sidebar, SidebarItem.CALORIES);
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

        calorieTarget = DashboardDAO.getCalorieTarget(userId);
        configureTable();
        configureFormMessage();
        loadEntries();

        targetListener = topic -> {
            if ("target_changed".equals(topic)) {
                Platform.runLater(() -> {
                    calorieTarget = DashboardDAO.getCalorieTarget(userId);
                    updateSummary();
                });
            }
        };
        UIEventBus.register(targetListener);
    }

    private void configureTable() {
        colFoodName.setCellValueFactory(new PropertyValueFactory<>("foodName"));
        colCalories.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getCalories()));
        colCalories.getStyleClass().add("calorie-column");
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate().format(tableDateFormat)));
        tableEntries.setItems(entries);
        tableEntries.setPlaceholder(new Label("No entries logged yet"));
        tableEntries.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tableEntries.setFixedCellSize(52);
        tableEntries.prefHeightProperty().bind(
            Bindings.size(entries).multiply(tableEntries.getFixedCellSize()).add(96));
        tableEntries.minHeightProperty().bind(tableEntries.prefHeightProperty());
        tableEntries.maxHeightProperty().bind(tableEntries.prefHeightProperty());

        colActions.setCellFactory(column -> new TableCell<>() {
            private final Button deleteButton = createDeleteButton();

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    setGraphic(new HBox(deleteButton));
                }
            }

            private Button createDeleteButton() {
                Button button = new Button("🗑");
                button.getStyleClass().add("delete-icon-button");
                button.setOnAction(evt -> {
                    CalorieEntry entry = getTableRow().getItem();
                    if (entry != null) {
                        handleDelete(entry);
                    }
                });
                return button;
            }
        });
    }

    private void configureFormMessage() {
        if (lblFormMessage != null) {
            lblFormMessage.setVisible(false);
            lblFormMessage.setManaged(false);
        }
    }

    private void loadEntries() {
        List<CalorieEntry> todaysEntries = CaloriesDAO.getEntriesForDate(userId, currentDate);
        entries.setAll(todaysEntries);
        updateSummary();
        // Notify other views that entries are available/updated
        UIEventBus.publish("entries_updated");
    }

    @FXML
    private void handleAddEntry() {
        String name = txtFoodName.getText().trim();
        String caloriesText = txtCalories.getText().trim();

        if (name.isEmpty() || caloriesText.isEmpty()) {
            setFormMessage("Please fill in both fields.", true);
            return;
        }

        double caloriesValue;
        try {
            caloriesValue = Double.parseDouble(caloriesText);
        } catch (NumberFormatException ex) {
            setFormMessage("Calories must be a valid number.", true);
            return;
        }

        if (caloriesValue <= 0) {
            setFormMessage("Calories must be greater than zero.", true);
            return;
        }

        CalorieEntry entry = CaloriesDAO.insertEntry(userId, name, caloriesValue, currentDate);
        if (entry != null) {
            txtFoodName.clear();
            txtCalories.clear();
            setFormMessage("Food entry added.", false);
            loadEntries();
            if (tableEntries != null) {
                tableEntries.refresh();
            }
            // Notify other parts of the UI to update (dashboard/target)
            UIEventBus.publish("calories_changed");
        } else {
            setFormMessage("Could not save entry. Try again.", true);
        }
    }

    private void handleDelete(CalorieEntry entry) {
        boolean deleted = CaloriesDAO.deleteEntry(entry.getId(), userId);
        if (deleted) {
            loadEntries();
            if (tableEntries != null) {
                tableEntries.refresh();
            }
            UIEventBus.publish("calories_changed");
        }
    }

    private void updateSummary() {
        double total = entries.stream().mapToDouble(CalorieEntry::getCalories).sum();
        int entryCount = entries.size();
        double average = entryCount == 0 ? 0 : total / entryCount;

        lblTotalCalories.setText(String.format("%.0f", total));
        lblEntries.setText(String.valueOf(entryCount));
        lblAverage.setText(String.format("%.0f", average));

        String statusText = total <= calorieTarget ? "On track" : "Over target";
        lblStatus.setText(statusText);
        lblStatus.getStyleClass().removeAll("status-danger", "status-success");
        lblStatus.getStyleClass().add(total <= calorieTarget ? "status-success" : "status-danger");

        lblFoodLogSubtitle.setText(entryCount + (entryCount == 1 ? " entry logged" : " entries logged"));
        lblTotalFooter.setText(String.format("%.0f kcal", total));
    }

    private void setFormMessage(String message, boolean isError) {
        if (lblFormMessage == null) {
            return;
        }
        if (message == null || message.isBlank()) {
            lblFormMessage.setText("");
            lblFormMessage.setVisible(false);
            lblFormMessage.setManaged(false);
            lblFormMessage.getStyleClass().removeAll("form-message-error", "form-message-success");
            return;
        }
        lblFormMessage.setText(message);
        lblFormMessage.setVisible(true);
        lblFormMessage.setManaged(true);
        lblFormMessage.getStyleClass().removeAll("form-message-error", "form-message-success");
        lblFormMessage.getStyleClass().add(isError ? "form-message-error" : "form-message-success");
    }

    // Navigation handlers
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
        // Already on calories view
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
