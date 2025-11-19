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
    
    // Create or Update profile
    public static boolean saveProfile(UserProfile profile) {
        UserProfile existing = getProfileByUserId(profile.getUserId());
        
        if (existing == null) {
            return createProfile(profile);
        } else {
            return updateProfile(profile);
        }
    }
    
    // Create new profile
    private static boolean createProfile(UserProfile profile) {
        String sql = "INSERT INTO profiles (user_id, nama, usia, berat, tinggi, gender) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, profile.getUserId());
            ps.setString(2, profile.getNama());
            ps.setInt(3, profile.getUsia());
            ps.setDouble(4, profile.getBerat());
            ps.setDouble(5, profile.getTinggi());
            ps.setString(6, profile.getGender());
            
            int result = ps.executeUpdate();
            System.out.println("Profile created successfully!");
            return result > 0;
            
        } catch (Exception e) {
            System.out.println("Error creating profile: " + e.getMessage());
            return false;
        }
    }
    
    // Update existing profile
    private static boolean updateProfile(UserProfile profile) {
        String sql = "UPDATE profiles SET nama = ?, usia = ?, berat = ?, tinggi = ?, gender = ? WHERE user_id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, profile.getNama());
            ps.setInt(2, profile.getUsia());
            ps.setDouble(3, profile.getBerat());
            ps.setDouble(4, profile.getTinggi());
            ps.setString(5, profile.getGender());
            ps.setInt(6, profile.getUserId());
            
            int result = ps.executeUpdate();
            System.out.println("Profile updated successfully!");
            return result > 0;
            
        } catch (Exception e) {
            System.out.println("Error updating profile: " + e.getMessage());
            return false;
        }
    }
}
