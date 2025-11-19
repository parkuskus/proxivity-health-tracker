package proxivity.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Database {

    private static final String DB_URL = "jdbc:sqlite:db/proxivity.db";

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(DB_URL);
            return conn;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Cannot connect to DB");
        }
    }

    public static void initialize() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // USERS
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL
                );
            """);

            // PROFILE
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS profiles (
                    user_id INTEGER PRIMARY KEY,
                    age INTEGER,
                    height REAL,
                    weight REAL,
                    activity_level TEXT,
                    target_calories INTEGER,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);

            // FOODS
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS foods (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    calories INTEGER NOT NULL
                );
            """);

            // ACTIVITIES
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS activities (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    calories_burned INTEGER NOT NULL
                );
            """);

            // DAILY LOGS
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS daily_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER,
                    date TEXT NOT NULL,
                    food_id INTEGER,
                    activity_id INTEGER,
                    FOREIGN KEY(user_id) REFERENCES users(id),
                    FOREIGN KEY(food_id) REFERENCES foods(id),
                    FOREIGN KEY(activity_id) REFERENCES activities(id)
                );
            """);

            // CALORIE TARGETS (for I-06)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS calorie_targets (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    target_kcal REAL NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);

            // USER SETTINGS (if not exists - stores current active target)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS user_settings (
                    user_id INTEGER PRIMARY KEY,
                    calorie_target INTEGER DEFAULT 2000,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);

            // SCHEDULE ITEMS (for I-08)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS schedule_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    judul TEXT NOT NULL,
                    deskripsi TEXT,
                    waktu_mulai TEXT NOT NULL,
                    waktu_selesai TEXT,
                    prioritas INTEGER DEFAULT 1,
                    status INTEGER DEFAULT 0,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);


            System.out.println("Database initialized!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
