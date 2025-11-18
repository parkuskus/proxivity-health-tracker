package proxivity.models;

import java.time.LocalDate;

public class ActivityEntry {
    private int id;
    private int userId;
    private String type;
    private double duration;
    private double caloriesBurned;
    private LocalDate date;

    public ActivityEntry(int id, int userId, String type, double duration, 
                         double caloriesBurned, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.duration = duration;
        this.caloriesBurned = caloriesBurned;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getType() { return type; }
    public double getDuration() { return duration; }
    public double getCaloriesBurned() { return caloriesBurned; }
    public LocalDate getDate() { return date; }
}
