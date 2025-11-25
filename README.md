# Proxivity
<p align="center">
  <img src="img/logo-proxivity-readme.png" alt="Proxivity Logo" width="300">
</p>

## 1. General Description

Proxivity is a JavaFX desktop application designed for personal health tracking. It enables users to record food consumption and physical activities, manage daily calorie targets, view daily and weekly summaries, and export printable reports. The user interface uses FXML views with a shared sidebar for consistent navigation.

## 2. Feature

* Food logging (both quick calorie entries and food-library based entries)
* Activity tracking with calories burned calculation
* Calorie target creation and progress visualization (daily target with progress indicator)
* Daily summary and 7-day trend charts
* Reports view with PDF export for sharing or archiving
* Shared sidebar navigation and responsive page layouts
* AI Healthbot Assistant

## 3. Installation

Prerequisites:
* Java JDK 17 or later (set `JAVA_HOME` accordingly)
* Maven (on your `PATH`)

Build and run (development):

```powershell
mvn clean compile javafx:run
```

Run from IDE: import the project as a Maven project and run the `MainApp` class.

Database:
* The app uses an embedded SQLite database. Schema and initial seed data are defined in `db/schema.sql`. The database is created/initialized by `proxivity.utils.Database` at application startup.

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

## 6. How to Contribute
1. Fork this repository
2. Create a new branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. Make your changes and commit them:
   ```bash
   git commit -m "This is my feature"
   ```
4. Push the changes to your branch:
   ```bash
   git push origin feature/your-feature-name
   ```
5. Open a new pull request. If the feature meet the criteria, your feature will be considered to be included in the project!

## 7. License
This project is licensed under the <u><a href="https://github.com/parkuskus/if2150-2025-k02-g02-proxivity/blob/main/LICENSE">MIT</a></u> License.

