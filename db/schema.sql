-- USERS (login)
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    fullname TEXT
);

-- PROFILE
CREATE TABLE IF NOT EXISTS profiles (
    idProfil INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    nama TEXT,
    usia INTEGER CHECK(usia > 0),
    berat REAL CHECK(berat > 0),
    tinggi REAL CHECK(tinggi > 0),
    gender TEXT CHECK (gender IN ('male', 'female')),
    FOREIGN KEY(user_id) REFERENCES users(id)
);

-- FOODS (kalori makanan)
CREATE TABLE IF NOT EXISTS foods (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    calories_per_serving REAL NOT NULL
);

-- ACTIVITIES
CREATE TABLE IF NOT EXISTS activities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    met_value REAL NOT NULL
);

-- DAILY LOG (rekap harian makanan & aktivitas)
CREATE TABLE IF NOT EXISTS daily_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    date TEXT,
    food_id INTEGER,
    activity_id INTEGER,
    amount REAL,            -- porsi atau menit
    calories REAL,          -- hasil perhitungan
    FOREIGN KEY(user_id) REFERENCES users(id),
    FOREIGN KEY(food_id) REFERENCES foods(id),
    FOREIGN KEY(activity_id) REFERENCES activities(id)
);

-- CALORIE TARGETS (for I-06)
CREATE TABLE IF NOT EXISTS calorie_targets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    target_kcal REAL NOT NULL,
    start_date TEXT NOT NULL,
    end_date TEXT,
    FOREIGN KEY(user_id) REFERENCES users(id)
);

-- SCHEDULE ITEMS (for I-08 TO DO LIST)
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
-- CALORIE ENTRIES (manual quick logs)
CREATE TABLE IF NOT EXISTS calorie_entries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    food_name TEXT NOT NULL,
    calories REAL NOT NULL,
    entry_date TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(user_id) REFERENCES users(id)
);
