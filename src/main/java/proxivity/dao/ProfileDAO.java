package proxivity.dao;

import proxivity.models.UserProfile;
import proxivity.utils.Database;
import java.sql.*;

public class ProfileDAO {
    
    // Get profile by user ID
    public static UserProfile getProfileByUserId(int userId) {
        String sql = "SELECT * FROM profiles WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return new UserProfile(
                    rs.getInt("idProfil"),
                    rs.getInt("user_id"),
                    rs.getString("nama"),
                    rs.getInt("usia"),
                    rs.getDouble("berat"),
                    rs.getDouble("tinggi"),
                    rs.getString("gender")
                );
            }
        } catch (Exception e) {
            System.out.println("Error getting profile: " + e.getMessage());
        }
        return null;
    }

    // Create new profile
    public static boolean createProfile(int userId, String nama, int usia, 
                                       double berat, double tinggi, String gender) {
        String sql = "INSERT INTO profiles(user_id, nama, usia, berat, tinggi, gender) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ps.setString(2, nama);
            ps.setInt(3, usia);
            ps.setDouble(4, berat);
            ps.setDouble(5, tinggi);
            ps.setString(6, gender);
            ps.executeUpdate();
            return true;
            
        } catch (Exception e) {
            System.out.println("Error creating profile: " + e.getMessage());
            return false;
        }
    }

    // Update profile
    public static boolean updateProfile(int userId, String nama, int usia, 
                                       double berat, double tinggi, String gender) {
        String sql = "UPDATE profiles SET nama=?, usia=?, berat=?, tinggi=?, gender=? " +
                     "WHERE user_id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, nama);
            ps.setInt(2, usia);
            ps.setDouble(3, berat);
            ps.setDouble(4, tinggi);
            ps.setString(5, gender);
            ps.setInt(6, userId);
            ps.executeUpdate();
            return true;
            
        } catch (Exception e) {
            System.out.println("Error updating profile: " + e.getMessage());
            return false;
        }
    }
}
