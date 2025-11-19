package proxivity.dao;

import proxivity.models.ScheduleItem;
import proxivity.utils.Database;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO {
    
    // Create a new schedule item
    public static boolean createScheduleItem(int userId, String judul, String deskripsi,
                                           LocalDateTime waktuMulai, LocalDateTime waktuSelesai,
                                           int prioritas) {
        String sql = "INSERT INTO schedule_items(user_id, judul, deskripsi, " +
                    "waktu_mulai, waktu_selesai, prioritas, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 0)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, judul);
            ps.setString(3, deskripsi);
            ps.setString(4, waktuMulai.toString());
            ps.setString(5, waktuSelesai != null ? waktuSelesai.toString() : null);
            ps.setInt(6, prioritas);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error creating schedule item: " + e.getMessage());
            return false;
        }
    }
    
    // Get all schedule items for a user on a specific date
    public static List<ScheduleItem> getScheduleByDate(int userId, LocalDate date) {
        List<ScheduleItem> items = new ArrayList<>();
        String sql = "SELECT * FROM schedule_items WHERE user_id = ? " +
                    "AND DATE(waktu_mulai) = ? ORDER BY waktu_mulai ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date.toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(extractScheduleItem(rs));
            }
        } catch (Exception e) {
            System.out.println("Error getting schedule by date: " + e.getMessage());
        }
        return items;
    }
    
    // Get all schedule items for a user (all dates)
    public static List<ScheduleItem> getAllSchedule(int userId) {
        List<ScheduleItem> items = new ArrayList<>();
        String sql = "SELECT * FROM schedule_items WHERE user_id = ? ORDER BY waktu_mulai DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(extractScheduleItem(rs));
            }
        } catch (Exception e) {
            System.out.println("Error getting all schedule: " + e.getMessage());
        }
        return items;
    }
    
    // Get pending (incomplete) items
    public static List<ScheduleItem> getPendingItems(int userId) {
        List<ScheduleItem> items = new ArrayList<>();
        String sql = "SELECT * FROM schedule_items WHERE user_id = ? AND status = 0 " +
                    "ORDER BY waktu_mulai ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(extractScheduleItem(rs));
            }
        } catch (Exception e) {
            System.out.println("Error getting pending items: " + e.getMessage());
        }
        return items;
    }
    
    // Update schedule item
    public static boolean updateScheduleItem(int itemId, String judul, String deskripsi,
                                           LocalDateTime waktuMulai, LocalDateTime waktuSelesai,
                                           int prioritas) {
        String sql = "UPDATE schedule_items SET judul = ?, deskripsi = ?, " +
                    "waktu_mulai = ?, waktu_selesai = ?, prioritas = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, judul);
            ps.setString(2, deskripsi);
            ps.setString(3, waktuMulai.toString());
            ps.setString(4, waktuSelesai != null ? waktuSelesai.toString() : null);
            ps.setInt(5, prioritas);
            ps.setInt(6, itemId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error updating schedule item: " + e.getMessage());
            return false;
        }
    }
    
    // Mark item as completed/incomplete
    public static boolean toggleStatus(int itemId) {
        String sql = "UPDATE schedule_items SET status = CASE WHEN status = 0 THEN 1 ELSE 0 END " +
                    "WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error toggling status: " + e.getMessage());
            return false;
        }
    }
    
    // Delete schedule item
    public static boolean deleteScheduleItem(int itemId) {
        String sql = "DELETE FROM schedule_items WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error deleting schedule item: " + e.getMessage());
            return false;
        }
    }
    
    // Helper method to extract ScheduleItem from ResultSet
    private static ScheduleItem extractScheduleItem(ResultSet rs) throws SQLException {
        LocalDateTime waktuSelesai = rs.getString("waktu_selesai") != null
                                   ? LocalDateTime.parse(rs.getString("waktu_selesai"))
                                   : null;
        return new ScheduleItem(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("judul"),
            rs.getString("deskripsi"),
            LocalDateTime.parse(rs.getString("waktu_mulai")),
            waktuSelesai,
            rs.getInt("prioritas"),
            rs.getInt("status")
        );
    }
}
