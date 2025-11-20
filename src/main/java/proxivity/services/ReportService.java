package proxivity.services;

import proxivity.models.*;
import proxivity.dao.*;
import proxivity.utils.SessionManager;

import java.time.LocalDate;
import java.util.List;

public class ReportService {

    public DailySummaryReport generateDailyReport(LocalDate date) {
        DailySummaryReport report = new DailySummaryReport();
        report.setDate(date);

        int userId = SessionManager.getCurrentUserId();

        // Get food entries (calories in) - using CalorieEntry
        List<CalorieEntry> calorieEntries = CaloriesDAO.getEntriesForDate(userId, date);
        
        // Convert CalorieEntry to FoodEntry for report
        List<FoodEntry> foodEntries = new java.util.ArrayList<>();
        for (CalorieEntry ce : calorieEntries) {
            foodEntries.add(new FoodEntry(ce.getId(), ce.getUserId(), 
                ce.getFoodName(), ce.getCalories(), ce.getDate()));
        }
        report.setFoodEntries(foodEntries);

        // Get activity entries (calories out) using the same source as dashboard
        List<ActivityEntry> activityEntries = DashboardDAO.getActivityEntriesByDate(userId, date);
        report.setActivityEntries(activityEntries);

        // Use DAO helpers to calculate totals to keep behavior consistent
        double totalCaloriesIn = DashboardDAO.getTotalCaloriesIn(userId, date);
        double totalCaloriesOut = DashboardDAO.getTotalCaloriesOut(userId, date);

        report.setCaloriesIn((int) totalCaloriesIn);
        report.setCaloriesOut((int) totalCaloriesOut);

        // Get calorie target
        CalorieTarget target = TargetDAO.getActiveTarget(userId, date);
        int targetValue = (target != null) ? (int) target.getTargetKcal() : 2000;
        report.setCalorieTarget(targetValue);

        // Calculate net calories
        report.setNetCalories((int) (totalCaloriesIn - totalCaloriesOut));

        return report;
    }
}
