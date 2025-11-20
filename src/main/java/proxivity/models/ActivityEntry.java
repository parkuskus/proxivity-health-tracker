package proxivity.models;

import java.time.LocalDate;

public class ActivityEntry {
    private int id;
    private int userId;
    private String type;
    private String note; // optional extra field for legacy constructor overloads
    private double duration;
    private double caloriesBurned;
    private LocalDate date;

    public ActivityEntry(int id, int userId, String type, double duration, 
                         double caloriesBurned, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.note = null;
        this.duration = duration;
        this.caloriesBurned = caloriesBurned;
        this.date = date;
    }

    // Backwards-compatible constructor used by some older DAO code
    public ActivityEntry(int id, int userId, String type, String note, double duration,
                         double caloriesBurned, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.note = note;
        this.duration = duration;
        this.caloriesBurned = caloriesBurned;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getType() { return type; }
    // Backwards-compatible accessor expected by some callers
    public String getName() { return type; }
    public String getNote() { return note; }
    public double getDuration() { return duration; }
    public double getCaloriesBurned() { return caloriesBurned; }
    public LocalDate getDate() { return date; }
}
