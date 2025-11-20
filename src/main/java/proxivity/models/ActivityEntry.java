package proxivity.models;

import java.time.LocalDate;

public class ActivityEntry {
    private int id;
    private int userId;
    private String name;
    private String type;
    private double durationMinutes;
    private double caloriesBurned;
    private LocalDate date;

    public ActivityEntry(int id, int userId, String name, String type, double durationMinutes, 
                         double caloriesBurned, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public double getDurationMinutes() { return durationMinutes; }
    public double getCaloriesBurned() { return caloriesBurned; }
    public LocalDate getDate() { return date; }
}
