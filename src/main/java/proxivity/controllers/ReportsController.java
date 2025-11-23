package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.models.ActivityEntry;
import proxivity.models.DailySummaryReport;
import proxivity.models.FoodEntry;
import proxivity.services.ReportService;
import proxivity.utils.PDFExporter;
import proxivity.utils.SessionManager;
import proxivity.utils.UIEventBus;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;
import javafx.application.Platform;

import java.time.LocalDate;
import java.util.List;

public class ReportsController {

    @FXML private DatePicker reportDatePicker;
    private UIEventBus.Listener uiListener;

    @FXML private Label lblSummaryDate;
    @FXML private Label lblCaloriesInValue;
    @FXML private Label lblCaloriesOutValue;
    @FXML private Label lblDailyTargetValue;
    @FXML private Label lblNetDifferenceValue;

    @FXML private VBox foodEntriesContainer;
    @FXML private VBox activityEntriesContainer;
    @FXML private VBox sidebar;

    @FXML private Label lblFoodTotal;
    @FXML private Label lblActivityTotal;

    @FXML private Button btnExportPdf;

    private final ReportService reportService = new ReportService();

    @FXML
    private void initialize() {
        int userId = SessionManager.getCurrentUserId();
        if (userId == -1) {
            MainApp.setRoot("LoginView");
            return;
        }
        SidebarHelper.highlightActive(sidebar, SidebarItem.REPORTS);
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
        LocalDate today = LocalDate.now();
        reportDatePicker.setValue(today);
        loadReportForDate(today);

        reportDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadReportForDate(newVal);
            }
        });

        // Register to receive updates when activities or calories change
        uiListener = new UIEventBus.Listener() {
            @Override
            public void onEvent(String topic) {
                if ("entries_updated".equals(topic)
                    || "activities_changed".equals(topic)
                    || "calories_changed".equals(topic)
                    || "target_changed".equals(topic)) {
                    Platform.runLater(() -> loadReportForDate(reportDatePicker.getValue()));
                }
            }
        };
        UIEventBus.register(uiListener);
    }

    // Optional: call this if controller is ever disposed to avoid leaks
    public void dispose() {
        if (uiListener != null) UIEventBus.unregister(uiListener);
    }

    private void loadReportForDate(LocalDate date) {
        DailySummaryReport report = reportService.generateDailyReport(date);
        if (report == null) {
            report = new DailySummaryReport();
        }

        List<FoodEntry> foods = report.getFoodEntries();
        List<ActivityEntry> activities = report.getActivityEntries();

        lblSummaryDate.setText("Date: " + date);

        // Update the stat values regardless of data availability
        int in = report.getCaloriesIn();
        int out = report.getCaloriesOut();
        int target = report.getCalorieTarget();
        int net = report.getNetCalories();

        lblCaloriesInValue.setText(String.valueOf(in));
        lblCaloriesOutValue.setText(String.valueOf(out));
        lblDailyTargetValue.setText(String.valueOf(target));

        String sign = net >= 0 ? "+" : "";
        lblNetDifferenceValue.setText(sign + net);

        loadFoodEntries(foods);
        loadActivityEntries(activities);
    }

    private void loadFoodEntries(List<FoodEntry> foods) {
        foodEntriesContainer.getChildren().clear();

        if (foods == null || foods.isEmpty()) {
            Label empty = new Label("No food entries for this day.");
            empty.getStyleClass().add("empty-text");
            foodEntriesContainer.getChildren().add(empty);
            lblFoodTotal.setText("0 kcal");
            return;
        }

        int total = 0;

        for (FoodEntry f : foods) {
            HBox row = new HBox(20);
            row.getStyleClass().addAll("entries-row", "food-entry-row");
            row.setPadding(new javafx.geometry.Insets(12, 16, 12, 16));

            Label name = new Label(f.getName());
            name.getStyleClass().add("entries-name");
            name.setStyle("-fx-text-fill: #4b5563;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            int kcal = (int) f.getCalories();
            Label kcalLabel = new Label(kcal + " kcal");
            kcalLabel.getStyleClass().addAll("entries-kcal", "food-entry-kcal");
            
            //teks berwarna biru
            kcalLabel.setStyle("-fx-text-fill: #1151ffff   ; -fx-padding: 6 12; -fx-background-radius: 6; -fx-font-weight: 600;");

            row.getChildren().addAll(name, spacer, kcalLabel);
            foodEntriesContainer.getChildren().add(row);

            total += kcal;
        }
        lblFoodTotal.setText(total + " kcal");
    }

    private void loadActivityEntries(List<ActivityEntry> activities) {
        activityEntriesContainer.getChildren().clear();

        if (activities == null || activities.isEmpty()) {
            Label empty = new Label("No activities for this day.");
            empty.getStyleClass().add("empty-text");
            activityEntriesContainer.getChildren().add(empty);
            lblActivityTotal.setText("0 kcal");
            return;
        }

        int total = 0;

        for (ActivityEntry a : activities) {
            HBox row = new HBox(20);
            row.getStyleClass().addAll("entries-row", "activity-entry-row");

            Label name = new Label(a.getName());
            name.getStyleClass().add("entries-name");
            name.setStyle("-fx-text-fill: #4b5563;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            int kcal = (int) a.getCaloriesBurned();
            Label kcalLabel = new Label(kcal + " kcal");
            kcalLabel.getStyleClass().addAll("entries-kcal", "activity-entry-kcal");
            kcalLabel.setStyle("-fx-text-fill: #fc722dff; -fx-padding: 6 12; -fx-background-radius: 6; -fx-font-weight: 600;");

            row.getChildren().addAll(name, spacer, kcalLabel);
            activityEntriesContainer.getChildren().add(row);

            total += kcal;
        }

        lblActivityTotal.setText(total + " kcal");
    }

    /* EXPORT PDF */
    @FXML
    private void handleExportPdf() {
        LocalDate date = reportDatePicker.getValue();
        if (date == null) {
            date = LocalDate.now();
        }
        DailySummaryReport report = reportService.generateDailyReport(date);
        if (report == null) {
            report = new DailySummaryReport();
        }
        
        boolean success = PDFExporter.exportDailyReport(report);
        if (success) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Successful");
            alert.setHeaderText("PDF Exported Successfully");
            alert.setContentText("Your daily report has been saved as a PDF file.");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Export Cancelled");
            alert.setHeaderText("PDF Export Cancelled");
            alert.setContentText("The export was cancelled or an error occurred.");
            alert.showAndWait();
        }
    }

    /* NAVIGATION */
    @FXML private void goToDashboard() { changeRoot("Dashboard"); }
    @FXML private void goToProfile()   { changeRoot("ProfileView"); }
    @FXML private void goToCalories()  { changeRoot("CaloriesView"); }
    @FXML private void goToActivities(){ changeRoot("ActivitiesView"); }
    @FXML private void goToTarget()    { changeRoot("TargetView"); }
    @FXML private void goToReports()   { /* already here */ }
    @FXML private void goToTodo()      { changeRoot("TodoView"); }
    @FXML private void goToChatbot()   { changeRoot("ChatbotView"); }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        changeRoot("LoginView");
    }

    private void changeRoot(String fxmlName) {
        try {
            MainApp.setRoot(fxmlName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
