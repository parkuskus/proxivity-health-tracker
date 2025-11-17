package proxivity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import proxivity.models.User;
import proxivity.utils.Database;

public class UserDAO {

    public static boolean register(String username, String password){
        String sql = "INSERT INTO users(username, password) VALUES (?, ?)" ;
        
        try(Connection conn = Database.getConnection() ; PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); 
            ps.setString(2, password);

            ps.executeUpdate() ;
            return true ;
        } catch (Exception e){
            System.out.println("Register error: " + e.getMessage()) ;
            return false; 
         }
    }

    public static User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // login gagal
    }
}
