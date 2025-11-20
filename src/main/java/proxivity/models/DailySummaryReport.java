package proxivity.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailySummaryReport {
    private LocalDate date;
    private int caloriesIn;
    private int caloriesOut;
    private int calorieTarget;
    private int netCalories;
    private List<FoodEntry> foodEntries;
    private List<ActivityEntry> activityEntries;

    public DailySummaryReport() {
        this.foodEntries = new ArrayList<>();
        this.activityEntries = new ArrayList<>();
    }

    // Getters and Setters
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getCaloriesIn() {
        return caloriesIn;
    }

    public void setCaloriesIn(int caloriesIn) {
        this.caloriesIn = caloriesIn;
    }

    public int getCaloriesOut() {
        return caloriesOut;
    }

    public void setCaloriesOut(int caloriesOut) {
        this.caloriesOut = caloriesOut;
    }

    public int getCalorieTarget() {
        return calorieTarget;
    }

    public void setCalorieTarget(int calorieTarget) {
        this.calorieTarget = calorieTarget;
    }

    public int getNetCalories() {
        return netCalories;
    }

    public void setNetCalories(int netCalories) {
        this.netCalories = netCalories;
    }

    public List<FoodEntry> getFoodEntries() {
        return foodEntries;
    }

    public void setFoodEntries(List<FoodEntry> foodEntries) {
        this.foodEntries = foodEntries;
    }

    public List<ActivityEntry> getActivityEntries() {
        return activityEntries;
    }

    public void setActivityEntries(List<ActivityEntry> activityEntries) {
        this.activityEntries = activityEntries;
    }
}
