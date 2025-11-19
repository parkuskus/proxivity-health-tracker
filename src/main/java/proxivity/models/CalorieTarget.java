package proxivity.models;

import java.time.LocalDate;

public class CalorieTarget {
    private int id;
    private int userId;
    private double targetKcal;
    private LocalDate startDate;
    private LocalDate endDate;
    
    public CalorieTarget(int id, int userId, double targetKcal, 
                        LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.userId = userId;
        this.targetKcal = targetKcal;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Check if target is active on a given date
    public boolean isActiveOn(LocalDate date) {
        if (date == null) return false;
        boolean afterStart = !date.isBefore(startDate);
        boolean beforeEnd = (endDate == null) || !date.isAfter(endDate);
        return afterStart && beforeEnd;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public double getTargetKcal() { return targetKcal; }
    public void setTargetKcal(double targetKcal) { this.targetKcal = targetKcal; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}
