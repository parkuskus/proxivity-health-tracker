package proxivity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import proxivity.models.User;
import proxivity.utils.Database;
import proxivity.utils.PasswordUtils;

public class UserDAO {

    public static boolean register(String username, String password){
        String sql = "INSERT INTO users(username, password) VALUES (?, ?)" ;
        
        // Hash password with Argon2id before storing
        String hashed = PasswordUtils.hashPassword(password);
        if (hashed == null) return false;

        try(Connection conn = Database.getConnection() ; PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); 
            ps.setString(2, hashed);

            ps.executeUpdate() ;
            return true ;
        } catch (Exception e){
            System.out.println("Register error: " + e.getMessage()) ;
            return false; 
         }
    }

    public static User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String storedHash = rs.getString("password");

                // First try Argon2 verification (expected for new users)
                if (PasswordUtils.verifyPassword(storedHash, password)) {
                    return new User(id, rs.getString("username"), storedHash);
                }

                // Fallback for legacy plaintext passwords stored in DB:
                // If the stored value does not look like an Argon2 hash and matches
                // the supplied password directly, upgrade to Argon2 by re-hashing.
                if (storedHash != null && !storedHash.startsWith("$argon2") && storedHash.equals(password)) {
                    // re-hash the plaintext password and update the DB
                    String newHash = PasswordUtils.hashPassword(password);
                    if (newHash != null) {
                        String updateSql = "UPDATE users SET password = ? WHERE id = ?";
                        try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                            upd.setString(1, newHash);
                            upd.setInt(2, id);
                            upd.executeUpdate();
                            // return authenticated user with new hash
                            return new User(id, rs.getString("username"), newHash);
                        } catch (Exception ex) {
                            // if update fails, log and continue to deny login
                            System.out.println("Failed to upgrade legacy password: " + ex.getMessage());
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // login failed
    }
}
