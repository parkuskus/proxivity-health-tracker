-- USERS (Authentication)
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    fullname TEXT
);

-- USER PROFILES (Personal Information)
CREATE TABLE IF NOT EXISTS profiles (
    idProfil INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    nama TEXT,
    usia INTEGER CHECK(usia > 0),
    berat REAL CHECK(berat > 0),
    tinggi REAL CHECK(tinggi > 0),
    gender TEXT CHECK (gender IN ('male', 'female')),
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- FOODS LIBRARY (Food Database)
CREATE TABLE IF NOT EXISTS foods (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    calories_per_serving REAL NOT NULL
);

-- ACTIVITIES LIBRARY (Exercise/Activity Database)
CREATE TABLE IF NOT EXISTS activities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    met_value REAL NOT NULL
);

-- DAILY LOGS (Food & Activity Tracking)
-- Used for both food consumption and activity tracking
CREATE TABLE IF NOT EXISTS daily_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    date TEXT NOT NULL,
    food_id INTEGER,              -- NULL if activity entry
    activity_id INTEGER,          -- NULL if food entry
    amount REAL,                  -- servings (food) or minutes (activity)
    calories REAL NOT NULL,       -- calculated calories
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY(food_id) REFERENCES foods(id) ON DELETE SET NULL,
    FOREIGN KEY(activity_id) REFERENCES activities(id) ON DELETE SET NULL,
    CHECK ((food_id IS NULL AND activity_id IS NOT NULL) OR 
           (food_id IS NOT NULL AND activity_id IS NULL))
);

-- CALORIE TARGETS (Target Management - I-06)
CREATE TABLE IF NOT EXISTS calorie_targets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    target_kcal REAL NOT NULL,
    start_date TEXT NOT NULL,
    end_date TEXT,
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- SCHEDULE ITEMS (To-Do List & Calendar - I-08)
CREATE TABLE IF NOT EXISTS schedule_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    judul TEXT NOT NULL,
    deskripsi TEXT,
    waktu_mulai TEXT NOT NULL,
    waktu_selesai TEXT,
    prioritas INTEGER DEFAULT 1,     -- 1=Low, 2=Medium, 3=High
    status INTEGER DEFAULT 0,        -- 0=Pending, 1=Completed
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- CALORIE ENTRIES (Quick Manual Food Logs)
-- Optional: For quick calorie logging without selecting from foods database
CREATE TABLE IF NOT EXISTS calorie_entries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    food_name TEXT NOT NULL,
    calories REAL NOT NULL,
    entry_date TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
);


-- Index for faster daily_logs queries by user and date
CREATE INDEX IF NOT EXISTS idx_daily_logs_user_date 
ON daily_logs(user_id, date);

-- Index for faster target lookups
CREATE INDEX IF NOT EXISTS idx_calorie_targets_user 
ON calorie_targets(user_id, start_date, end_date);

-- Index for faster schedule lookups
CREATE INDEX IF NOT EXISTS idx_schedule_items_user_date 
ON schedule_items(user_id, waktu_mulai);

-- Index for faster calorie entries lookup
CREATE INDEX IF NOT EXISTS idx_calorie_entries_user_date 
ON calorie_entries(user_id, entry_date);

-- Insert default activities if table is empty
INSERT OR IGNORE INTO activities (name, met_value) VALUES
    ('Running', 8.0),
    ('Cycling', 6.0),
    ('Walking', 4.0),
    ('Swimming', 7.0),
    ('Yoga', 3.5),
    ('Dancing', 5.0),
    ('HIIT', 10.0),
    ('Stretching', 2.5);

-- Insert common foods if table is empty
INSERT OR IGNORE INTO foods (name, calories_per_serving) VALUES
    ('Rice (1 cup)', 206),
    ('Chicken Breast (100g)', 165),
    ('Apple', 95),
    ('Banana', 105),
    ('Egg', 78),
    ('Bread (1 slice)', 79),
    ('Milk (1 cup)', 149),
    ('Oatmeal (1 cup)', 154);