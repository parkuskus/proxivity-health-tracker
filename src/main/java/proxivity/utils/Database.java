package proxivity.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:sqlite:db/proxivity.db";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Table: users
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL
                );
            """);

            // Table: profiles
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS profiles (
                    idProfil INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    nama TEXT,
                    usia INTEGER CHECK(usia > 0),
                    berat REAL CHECK(berat > 0),
                    tinggi REAL CHECK(tinggi > 0),
                    gender TEXT CHECK (gender IN ('Male', 'Female', 'Other')),
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);

            // Table: foods
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS foods (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    calories_per_serving REAL NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // Table: activities
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS activities (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    met_value REAL NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // Table: daily_logs
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS daily_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    date TEXT NOT NULL,
                    food_id INTEGER,
                    servings REAL DEFAULT 1.0,
                    calories REAL DEFAULT 0,
                    activity_id INTEGER,
                    duration_minutes REAL,
                    FOREIGN KEY(user_id) REFERENCES users(id),
                    FOREIGN KEY(food_id) REFERENCES foods(id),
                    FOREIGN KEY(activity_id) REFERENCES activities(id)
                );
            """);

            // If an older DB exists without certain columns, try to add them safely
            try {
                stmt.execute("ALTER TABLE daily_logs ADD COLUMN calories REAL DEFAULT 0;");
            } catch (Exception ignore) {
                // Column probably already exists — ignore
            }

            // Ensure an `amount` column exists (used by DAOs as servings/minutes)
            try {
                stmt.execute("ALTER TABLE daily_logs ADD COLUMN amount REAL DEFAULT 0;");
            } catch (Exception ignore) {
                // already present
            }

            // Ensure a created_at timestamp is available for ordering
            try {
                stmt.execute("ALTER TABLE daily_logs ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;");
            } catch (Exception ignore) {
                // already present
            }

            // If older columns like `servings` or `duration_minutes` exist, copy their values into `amount`
            try {
                // Copy servings -> amount where amount is zero or null
                stmt.execute("UPDATE daily_logs SET amount = servings WHERE (amount IS NULL OR amount = 0) AND typeof(servings) IN ('real','integer');");
            } catch (Exception ignore) {
                // ignore if servings doesn't exist
            }
            try {
                // Copy duration_minutes -> amount for activity entries
                stmt.execute("UPDATE daily_logs SET amount = duration_minutes WHERE (amount IS NULL OR amount = 0) AND typeof(duration_minutes) IN ('real','integer');");
            } catch (Exception ignore) {
                // ignore if duration_minutes doesn't exist
            }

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
            // Table: user_settings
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

            // Table: calorie_entries (user specific quick logs)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS calorie_entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    food_name TEXT NOT NULL,
                    calories REAL NOT NULL,
                    entry_date TEXT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY(user_id) REFERENCES users(id)
                );
            """);


            System.out.println("Database initialized!");

        } catch (Exception e) {
            System.out.println("Database init error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}