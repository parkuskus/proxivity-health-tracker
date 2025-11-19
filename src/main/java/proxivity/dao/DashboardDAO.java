package proxivity.dao;

import proxivity.models.*;
import proxivity.utils.Database;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {
    // Get food entries for today
    public static List<FoodEntry> getTodayFoodEntries(int userId) {
        List<FoodEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM daily_logs WHERE user_id = ? " +
                     "AND date = ? AND food_id IS NOT NULL";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ps.setString(2, LocalDate.now().toString());
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                // Get food details
                String foodSql = "SELECT name, calories_per_serving FROM foods WHERE id = ?";
                PreparedStatement foodPs = conn.prepareStatement(foodSql);
                foodPs.setInt(1, rs.getInt("food_id"));
                ResultSet foodRs = foodPs.executeQuery();
                
                if (foodRs.next()) {
                    entries.add(new FoodEntry(
                        rs.getInt("id"),
                        userId,
                        foodRs.getString("name"),
                        foodRs.getDouble("calories_per_serving") * rs.getDouble("servings"),
                        LocalDate.parse(rs.getString("date"))
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Error getting food entries: " + e.getMessage());
        }
        return entries;
    }

    // Get activity entries for today
    public static List<ActivityEntry> getTodayActivityEntries(int userId) {
        List<ActivityEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM daily_logs WHERE user_id = ? " +
                     "AND date = ? AND activity_id IS NOT NULL";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ps.setString(2, LocalDate.now().toString());
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                // Get activity details
                String actSql = "SELECT name, met_value FROM activities WHERE id = ?";
                PreparedStatement actPs = conn.prepareStatement(actSql);
                actPs.setInt(1, rs.getInt("activity_id"));
                ResultSet actRs = actPs.executeQuery();
                
                if (actRs.next()) {
                    double duration = rs.getDouble("duration_minutes");
                    double met = actRs.getDouble("met_value");
                    // Get user weight for calorie calculation
                    UserProfile profile = ProfileDAO.getProfileByUserId(userId);
                    double calories = 0;
                    if (profile != null) {
                        calories = met * profile.getBerat() * (duration / 60.0);
                    }
                    
                    entries.add(new ActivityEntry(
                        rs.getInt("id"),
                        userId,
                        actRs.getString("name"),
                        duration,
                        calories,
                        LocalDate.parse(rs.getString("date"))
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Error getting activity entries: " + e.getMessage());
        }
        return entries;
    }

    // Get calorie target (default 2000 if not set)
    public static int getCalorieTarget(int userId) {
        String sql = "SELECT calorie_target FROM user_settings WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("calorie_target");
            }
        } catch (Exception e) {
            System.out.println("Error getting calorie target: " + e.getMessage());
        }
        return 2000; // Default
    }

    // Get total calories IN for a specific date
    public static double getTotalCaloriesIn(int userId, LocalDate date) {
        String sql = "SELECT SUM(calories) FROM daily_logs " +
                    "WHERE user_id = ? AND date = ? AND food_id IS NOT NULL";
        try (Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            System.out.println("Error getting total calories in: " + e.getMessage());
        }
        return 0.0;
    }

    // Get total calories OUT (burned) for a specific date
    public static double getTotalCaloriesOut(int userId, LocalDate date) {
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
            System.out.println("Error getting total calories out: " + e.getMessage());
        }
        return 0.0;
    }

}
