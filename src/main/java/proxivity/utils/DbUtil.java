package proxivity.utils;

import java.sql.Connection;
import java.sql.DriverManager;

public class DbUtil {

    private static final String URL = "jdbc:sqlite:proxivity.db";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
