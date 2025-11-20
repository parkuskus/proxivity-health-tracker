package proxivity.dao;

import proxivity.models.ActivityEntry;
import proxivity.utils.Database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ActivitiesDAO {
    
    // Get all activity entries for a user on a specific date
    public static List<ActivityEntry> getActivitiesByDate(int userId, LocalDate date) {
        List<ActivityEntry> activities = new ArrayList<>();
        String sql = "SELECT dl.id, dl.user_id, a.name, dl.amount, dl.calories, dl.date " +
                    "FROM daily_logs dl " +
                    "JOIN activities a ON dl.activity_id = a.id " +
                    "WHERE dl.user_id = ? AND dl.date = ? AND dl.activity_id IS NOT NULL " +
                    "ORDER BY dl.id DESC";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                activities.add(new ActivityEntry(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("name"),           // type
                    rs.getDouble("amount"),         // duration
                    rs.getDouble("calories"),       // caloriesBurned
                    LocalDate.parse(rs.getString("date"))
                ));
            }
        } catch (Exception e) {
            System.out.println("Error getting activities by date: " + e.getMessage());
        }
        return activities;
    }
    
    // Get today's activities for a user
    public static List<ActivityEntry> getTodayActivities(int userId) {
        return getActivitiesByDate(userId, LocalDate.now());
    }
    
    // Add a new activity entry
    public static boolean addActivity(int userId, String activityName, double duration, double calories) {
        // First, get or create the activity in activities table
        int activityId = getOrCreateActivity(activityName, 5.0); // default MET value
        
        if (activityId == -1) {
            return false;
        }
        
        String sql = "INSERT INTO daily_logs(user_id, date, activity_id, amount, calories) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, LocalDate.now().toString());
            ps.setInt(3, activityId);
            ps.setDouble(4, duration);
            ps.setDouble(5, calories);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error adding activity: " + e.getMessage());
            return false;
        }
    }
    
    // Delete an activity entry
    public static boolean deleteActivity(int entryId) {
        String sql = "DELETE FROM daily_logs WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, entryId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error deleting activity: " + e.getMessage());
            return false;
        }
    }
    
    // Get total calories burned for a user on a specific date
    public static double getTotalCaloriesBurned(int userId, LocalDate date) {
        String sql = "SELECT SUM(calories) FROM daily_logs " +
                    "WHERE user_id = ? AND date = ? AND activity_id IS NOT NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            System.out.println("Error getting total calories burned: " + e.getMessage());
        }
        return 0.0;
    }
    
    // Get total duration for a user on a specific date
    public static double getTotalDuration(int userId, LocalDate date) {
        String sql = "SELECT SUM(amount) FROM daily_logs " +
                    "WHERE user_id = ? AND date = ? AND activity_id IS NOT NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            System.out.println("Error getting total duration: " + e.getMessage());
        }
        return 0.0;
    }
    
    // Get activity count for a user on a specific date
    public static int getActivityCount(int userId, LocalDate date) {
        String sql = "SELECT COUNT(*) FROM daily_logs " +
                    "WHERE user_id = ? AND date = ? AND activity_id IS NOT NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.out.println("Error getting activity count: " + e.getMessage());
        }
        return 0;
    }
    
    // Helper method: Get or create activity in activities table
    private static int getOrCreateActivity(String activityName, double metValue) {
        // First check if activity exists
        String checkSql = "SELECT id FROM activities WHERE name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, activityName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (Exception e) {
            System.out.println("Error checking activity: " + e.getMessage());
        }
        
        // If not exists, create it
        String insertSql = "INSERT INTO activities(name, met_value) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, activityName);
            ps.setDouble(2, metValue);
            ps.executeUpdate();
            
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (Exception e) {
            System.out.println("Error creating activity: " + e.getMessage());
        }
        
        return -1;
    }
    
    // Initialize default activities if table is empty
    public static void initializeDefaultActivities() {
        String checkSql = "SELECT COUNT(*) FROM activities";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Table is empty, insert defaults
                String insertSql = "INSERT INTO activities(name, met_value) VALUES (?, ?)";
                PreparedStatement ps = conn.prepareStatement(insertSql);
                
                String[][] defaultActivities = {
                    {"Running", "8.0"},
                    {"Cycling", "6.0"},
                    {"Walking", "4.0"},
                    {"Swimming", "7.0"},
                    {"Yoga", "3.5"},
                    {"Dancing", "5.0"},
                    {"HIIT", "10.0"},
                    {"Stretching", "2.5"}
                };
                
                for (String[] activity : defaultActivities) {
                    ps.setString(1, activity[0]);
                    ps.setDouble(2, Double.parseDouble(activity[1]));
                    ps.executeUpdate();
                }
            }
        } catch (Exception e) {
            System.out.println("Error initializing activities: " + e.getMessage());
        }
    }
}