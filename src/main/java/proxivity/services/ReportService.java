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

        // Get activity entries (calories out)
        // TODO: Implement activity entries retrieval when ActivityDAO is available
        // For now, using empty list
        List<ActivityEntry> activityEntries = new java.util.ArrayList<>();
        report.setActivityEntries(activityEntries);

        // Calculate total calories in
        int totalCaloriesIn = (int) foodEntries.stream()
                .mapToDouble(FoodEntry::getCalories)
                .sum();
        report.setCaloriesIn(totalCaloriesIn);

        // Calculate total calories out
        int totalCaloriesOut = (int) activityEntries.stream()
                .mapToDouble(ActivityEntry::getCaloriesBurned)
                .sum();
        report.setCaloriesOut(totalCaloriesOut);

        // Get calorie target
        CalorieTarget target = TargetDAO.getActiveTarget(userId, date);
        int targetValue = (target != null) ? (int) target.getTargetKcal() : 2000;
        report.setCalorieTarget(targetValue);

        // Calculate net calories
        report.setNetCalories(totalCaloriesIn - totalCaloriesOut);

        return report;
    }
}
