package proxivity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import proxivity.models.ActivityEntry;
import proxivity.models.CalorieTarget;
import proxivity.models.FoodEntry;
import proxivity.utils.Database;

public class DashboardDAO {
    
    // Get food entries by specific date
    public static List<FoodEntry> getFoodEntriesByDate(int userId, LocalDate date) {
        List<FoodEntry> entries = new ArrayList<>();
        String sql = "SELECT dl.id, f.name, (f.calories_per_serving * dl.amount) as total_calories, dl.date " +
                     "FROM daily_logs dl " +
                     "JOIN foods f ON dl.food_id = f.id " +
                     "WHERE dl.user_id = ? AND dl.date = ? AND dl.food_id IS NOT NULL";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                entries.add(new FoodEntry(
                    rs.getInt("id"),
                    userId,
                    rs.getString("name"),
                    rs.getDouble("total_calories"),
                    date
                ));
            }
        } catch (Exception e) {
            System.out.println("Error getting food entries by date: " + e.getMessage());
        }
        
            // Also include free-text calorie_entries (quick logs)
            String sql2 = "SELECT id, food_name, calories, entry_date FROM calorie_entries " +
                          "WHERE user_id = ? AND entry_date = ? ORDER BY created_at DESC";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps2 = conn.prepareStatement(sql2)) {

                ps2.setInt(1, userId);
                ps2.setString(2, date.toString());
                ResultSet rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    entries.add(new FoodEntry(
                        rs2.getInt("id"),
                        userId,
                        rs2.getString("food_name"),
                        rs2.getDouble("calories"),
                        date
                    ));
                }
            } catch (Exception e) {
                System.out.println("Error getting calorie_entries for date: " + e.getMessage());
            }
        return entries;
    }
    
    // Get activity entries by specific date
    public static List<ActivityEntry> getActivityEntriesByDate(int userId, LocalDate date) {
        List<ActivityEntry> entries = new ArrayList<>();
        String sql = "SELECT dl.id, dl.user_id, a.name, dl.amount, " +
                     "COALESCE(dl.calories, 0) AS calories_burned, dl.date " +
                     "FROM daily_logs dl " +
                     "JOIN activities a ON dl.activity_id = a.id " +
                     "WHERE dl.user_id = ? AND dl.date = ? AND dl.activity_id IS NOT NULL";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                // Construct using ActivityEntry(id, userId, type, duration, caloriesBurned, date)
                entries.add(new ActivityEntry(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("name"),           // type/name
                    rs.getDouble("amount"),         // duration (minutes)
                    rs.getDouble("calories_burned"),// caloriesBurned stored in daily_logs
                    date
                ));
            }
        } catch (Exception e) {
            System.out.println("Error getting activity entries by date: " + e.getMessage());
        }
        return entries;
    }
    
    // Get today's food entries
    public static List<FoodEntry> getTodayFoodEntries(int userId) {
        return getFoodEntriesByDate(userId, LocalDate.now());
    }
    
    // Get today's activity entries
    public static List<ActivityEntry> getTodayActivityEntries(int userId) {
        return getActivityEntriesByDate(userId, LocalDate.now());
    }
    
    // Get calorie target (default 2000)
    public static int getCalorieTarget(int userId) {
        CalorieTarget activeTarget = TargetDAO.getActiveTarget(userId, LocalDate.now());
        if (activeTarget != null) {
            return (int) Math.round(activeTarget.getTargetKcal());
        }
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
        double total = 0.0;
        // Sum from daily_logs where food_id present
        String dailySql = "SELECT SUM(calories) FROM daily_logs WHERE user_id = ? AND date = ? AND food_id IS NOT NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(dailySql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total += rs.getDouble(1);
        } catch (Exception e) {
            System.out.println("Error getting total calories in (daily_logs): " + e.getMessage());
        }

        // Sum from calorie_entries quick logs
        String quickSql = "SELECT SUM(calories) FROM calorie_entries WHERE user_id = ? AND entry_date = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps2 = conn.prepareStatement(quickSql)) {
            ps2.setInt(1, userId);
            ps2.setString(2, date.toString());
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) total += rs2.getDouble(1);
        } catch (Exception e) {
            System.out.println("Error getting total calories in (calorie_entries): " + e.getMessage());
        }

        return total;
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