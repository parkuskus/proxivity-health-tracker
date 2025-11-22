# Proxivity

## 1. General Description

Proxivity is a JavaFX desktop application designed for personal health tracking. It enables users to record food consumption and physical activities, manage daily calorie targets, view daily and weekly summaries, and export printable reports. The user interface uses FXML views with a shared sidebar for consistent navigation.

## 2. Feature

- Food logging (both quick calorie entries and food-library based entries)
- Activity tracking with calories burned calculation
- Calorie target creation and progress visualization (daily target with progress indicator)
- Daily summary and 7-day trend charts
- Reports view with PDF export for sharing or archiving
- Shared sidebar navigation and responsive page layouts

## 3. Installation

Prerequisites:
- Java JDK 17 or later (set `JAVA_HOME` accordingly)
- Maven (on your `PATH`)

Build and run (development):

```powershell
mvn clean compile javafx:run
```

Run from IDE: import the project as a Maven project and run the `MainApp` class.

Database:
- The app uses an embedded SQLite database. Schema and initial seed data are defined in `db/schema.sql`. The database is created/initialized by `proxivity.utils.Database` at application startup.

## 4. Contributors

| No. | Name                                | Student ID |
| --- | ----------------------------------- | ---------- |
| 1   | Athilla Zaidan Zidna Fann           | 13524068   |
| 2   | Bryan Pratama Putra Hendra         | 13524067   |
| 3   | Kurt Mikhael Purba                 | 13524065   |
| 4   | Muhammad Aufar Rizqi Kusuma        | 13524061   |
| 5   | Philipp Hamara                     | 13524101   |

## 5. Directory Structure

A concise, high-level view of the repository layout. Avoids file-level detail and focuses on main folders and responsibilities.

```text
repo-root/
├── pom.xml           # Maven build file
├── db/               # database schema and seed data
├── proxivity/        # main application module (Java source + resources)
│   ├── controllers/  # UI controllers
│   ├── dao/          # data access objects (DB layer)
│   ├── models/       # domain models
│   ├── services/     # business logic helpers
│   └── utils/        # utility helpers (DB, session, PDF, UI)
├── src/              # alternative/IDE source layout
├── target/           # build output
└── README.md
```

This simplified structure keeps the README readable while still communicating where to find UI code, DB access, and utilities.

## 6. How to contribute

1. Fork the repository and create a feature branch named `feature/<short-description>`.
2. Make focused, testable changes and add brief comments where logic may be non-obvious.
3. Run the application locally to verify UI flows and database behavior.
4. Commit with clear messages and open a pull request describing the change and any manual verification steps.

Code style:
- Keep controller logic focused on UI concerns; place database logic in `dao` and business logic in `services`.

## 7. License
This project is licensed under the <u><a href="https://github.com/parkuskus/Makalah-Matdis-RSA_AES_Encryption/blob/main/LICENSE">MIT</a></u> License.

