package proxivity.models;

import java.time.LocalDate;

public class FoodEntry {
    private int id;
    private int userId;
    private String name;
    private double calories;
    private LocalDate date;

    public FoodEntry(int id, int userId, String name, double calories, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.calories = calories;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public double getCalories() { return calories; }
    public LocalDate getDate() { return date; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setCalories(double calories) { this.calories = calories; }
}
