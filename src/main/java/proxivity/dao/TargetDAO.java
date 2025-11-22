package proxivity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import proxivity.models.CalorieTarget;
import proxivity.utils.Database;

public class TargetDAO {
    
    // Create a new calorie target
    public static boolean createTarget(int userId, double targetKcal, 
                                      LocalDate startDate, LocalDate endDate) {
        String sql = "INSERT INTO calorie_targets(user_id, target_kcal, start_date, end_date) " +
                    "VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDouble(2, targetKcal);
            ps.setString(3, startDate.toString());
            ps.setString(4, endDate != null ? endDate.toString() : null);
            ps.executeUpdate();
            syncUserSettingsTarget(userId);
            return true;
        } catch (Exception e) {
            System.out.println("Error creating target: " + e.getMessage());
            return false;
        }
    }
    
    // Get active target for user on a specific date
    public static CalorieTarget getActiveTarget(int userId, LocalDate date) {
        String sql = "SELECT * FROM calorie_targets WHERE user_id = ? " +
                "AND start_date <= ? " +
                "AND (end_date IS NULL OR end_date >= ?) " +
                "ORDER BY start_date DESC, id DESC LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ps.setString(3, date.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractTarget(rs);
            }
        } catch (Exception e) {
            System.out.println("Error getting active target: " + e.getMessage());
        }
        return null;
    }
    
    // Get all targets for a user
    public static List<CalorieTarget> getAllTargets(int userId) {
        List<CalorieTarget> targets = new ArrayList<>();
        String sql = "SELECT * FROM calorie_targets WHERE user_id = ? ORDER BY start_date DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                targets.add(extractTarget(rs));
            }
        } catch (Exception e) {
            System.out.println("Error getting all targets: " + e.getMessage());
        }
        return targets;
    }
    
    // Update target
    public static boolean updateTarget(int targetId, int userId, double newTargetKcal, 
                                      LocalDate newEndDate) {
        String sql = "UPDATE calorie_targets SET target_kcal = ?, end_date = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newTargetKcal);
            ps.setString(2, newEndDate != null ? newEndDate.toString() : null);
            ps.setInt(3, targetId);
            ps.executeUpdate();
            syncUserSettingsTarget(userId);
            return true;
        } catch (Exception e) {
            System.out.println("Error updating target: " + e.getMessage());
            return false;
        }
    }
    
    // Delete target
    public static boolean deleteTarget(int targetId, int userId) {
        String sql = "DELETE FROM calorie_targets WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, targetId);
            ps.executeUpdate();
            syncUserSettingsTarget(userId);
            return true;
        } catch (Exception e) {
            System.out.println("Error deleting target: " + e.getMessage());
            return false;
        }
    }
    
    // Calculate progress percentage (calories consumed / target)
    public static double getProgressPercentage(int userId, LocalDate date) {
        CalorieTarget target = getActiveTarget(userId, date);
        if (target == null) return 0.0;
        
        // Get total calories consumed today
        double caloriesIn = DashboardDAO.getTotalCaloriesIn(userId, date);
        
        return (caloriesIn / target.getTargetKcal()) * 100.0;
    }
    
    // Helper method to extract CalorieTarget from ResultSet
    private static CalorieTarget extractTarget(ResultSet rs) throws SQLException {
        LocalDate endDate = rs.getString("end_date") != null 
                          ? LocalDate.parse(rs.getString("end_date")) 
                          : null;
        return new CalorieTarget(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getDouble("target_kcal"),
            LocalDate.parse(rs.getString("start_date")),
            endDate
        );
    }

    private static void syncUserSettingsTarget(int userId) {
        CalorieTarget active = getActiveTarget(userId, LocalDate.now());
        int targetValue = active != null ? (int) Math.round(active.getTargetKcal()) : 2000;
        String sql = "INSERT INTO user_settings(user_id, calorie_target) VALUES(?, ?) " +
                     "ON CONFLICT(user_id) DO UPDATE SET calorie_target = excluded.calorie_target";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, targetValue);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error syncing user target: " + e.getMessage());
        }
    }
}
