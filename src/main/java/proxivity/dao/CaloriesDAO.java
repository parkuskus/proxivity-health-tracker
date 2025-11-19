package proxivity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import proxivity.models.CalorieEntry;
import proxivity.utils.Database;

public class CaloriesDAO {

    public static List<CalorieEntry> getEntriesForDate(int userId, LocalDate date) {
        List<CalorieEntry> entries = new ArrayList<>();
        String sql = "SELECT id, food_name, calories, entry_date FROM calorie_entries " +
                     "WHERE user_id = ? AND entry_date = ? " +
                     "ORDER BY datetime(created_at) DESC, id DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                entries.add(new CalorieEntry(
                        rs.getInt("id"),
                        userId,
                        rs.getString("food_name"),
                        rs.getDouble("calories"),
                        LocalDate.parse(rs.getString("entry_date"))
                ));
            }

        } catch (Exception e) {
            System.out.println("Error fetching calorie entries: " + e.getMessage());
        }
        return entries;
    }

    public static CalorieEntry insertEntry(int userId, String foodName, double calories, LocalDate date) {
        String sql = "INSERT INTO calorie_entries (user_id, food_name, calories, entry_date) VALUES (?,?,?,?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setString(2, foodName);
            ps.setDouble(3, calories);
            ps.setString(4, date.toString());
            int affected = ps.executeUpdate();

            if (affected > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    return new CalorieEntry(
                            keys.getInt(1),
                            userId,
                            foodName,
                            calories,
                            date
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("Error inserting calorie entry: " + e.getMessage());
        }
        return null;
    }

    public static boolean deleteEntry(int entryId, int userId) {
        String sql = "DELETE FROM calorie_entries WHERE id = ? AND user_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, entryId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error deleting calorie entry: " + e.getMessage());
            return false;
        }
    }
}
