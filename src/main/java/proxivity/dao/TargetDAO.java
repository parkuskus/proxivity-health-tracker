package proxivity.dao;

import proxivity.models.CalorieTarget;
import proxivity.utils.Database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
                    "ORDER BY start_date DESC LIMIT 1";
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
    public static boolean updateTarget(int targetId, double newTargetKcal, 
                                      LocalDate newEndDate) {
        String sql = "UPDATE calorie_targets SET target_kcal = ?, end_date = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newTargetKcal);
            ps.setString(2, newEndDate != null ? newEndDate.toString() : null);
            ps.setInt(3, targetId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error updating target: " + e.getMessage());
            return false;
        }
    }
    
    // Delete target
    public static boolean deleteTarget(int targetId) {
        String sql = "DELETE FROM calorie_targets WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, targetId);
            ps.executeUpdate();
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
}
