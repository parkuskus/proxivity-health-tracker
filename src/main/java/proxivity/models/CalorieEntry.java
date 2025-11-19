package proxivity.models;

import java.time.LocalDate;

public class CalorieEntry {
    private final int id;
    private final int userId;
    private final String foodName;
    private final double calories;
    private final LocalDate date;

    public CalorieEntry(int id, int userId, String foodName, double calories, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.foodName = foodName;
        this.calories = calories;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getCalories() {
        return calories;
    }

    public LocalDate getDate() {
        return date;
    }
}
