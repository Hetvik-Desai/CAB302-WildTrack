# WildTrack: Project Structure

This document explains our project's folder structure and who owns which part of the codebase. Read this before writing any code so we avoid merge conflicts and stay out of each other's way.

---

## 1. Folder Layout

```
Animal Migration Tracker/
├── pom.xml
├── data/
│   └── wildtrack.db                 # ignored by Git, generated locally
├── src/
│   ├── main/
│   │   ├── java/com/wildtrack/
│   │   │   ├── App.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── database/
│   │   │   ├── model/
│   │   │   └── service/
        │        └── integrity/
│   │   └── resources/com/wildtrack/
│   │       ├── fxml/
│   │       ├── sql/
            │   ├── schema.sql
│   │       │   └── seed_data.sql
│   │       └── css/
│   └── test/
│        └── java/com/wildtrack/
│           ├── controller/
│           └── service/
│               └── integrity/
└── .gitignore
```

## 2. What Each Folder Is For

| Folder | What lives here                                                                                                                                                                                                                                              | Simple analogy                                                                                           |
|---|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------|
| `pom.xml` | Maven build file - lists dependencies (JavaFX, SQLite JDBC, JUnit)                                                                                                                                                                                           | The shopping list for the project                                                                        |
| `data/wildtrack.db` | local SQLite database file. Never committed - everyone generates their own from the schema scripts                                                                                                                                                           | Your personal copy of the pantry                                                                         |
| `App.java` | The entry point - launches the app                                                                                                                                                                                                                           | The front door                                                                                           |
| `config/` | App-wide settings: DB config, role/persona routing rules                                                                                                                                                                                                     | The kitchen's ground rules                                                                               |
| `controller/` | Handles UI events (clicks, form input). One controller per screen, paired with a FXML file. `NavBarController` drives the shared navigation bar.                                                                                                             | The waiter - takes requests, brings back results                                                         |
| `service/` | Business logic and decision-making (e.g. "should this trigger a migration alert?"). `service/integrity/` holds the data-integrity checks                                                                                                                     | The recipes                                                                                              |                                                        
| `dao/` | The ONLY place that talks directly to SQLite (raw SQL lives here). Each DAO is an interface with a `Sqlite...DAO` implementation (e.g. `UserDAO` / `SqliteUserDAO`). `DataAccessException` wraps database failures so technical details never reach the user | The person who fetches ingredients from the fridge                                                       |
| `database/` | Opens/closes the SQLite connection, runs schema setup.                                                                                                                                                                                                       | The fridge itself.                                                                                       |
| `model/` | Plain data classes: `Animal`, `Sighting`, `User`, `Species`, `MigrationRecord`, `EnvironmentalData`, 'Report'. No logic, just data.                                                                                                                          | The ingredients                                                                                          
| `fxml/` | JavaFX screen layouts (XML). Pairs 1:1 with a controller                                                                                                                                                                                                     | The blueprint for each screen                                                                            |
| `sql/` | `schema.sql` creates the tables and `seed_data.sql` loads mock data (including edge cases such as empty states, deactivated accounts and flagged sightings). Everyone runs these locally to build their own `wildtrack.db`                                   | The recipe book (shared, not the actual food)      |
| `css/` | Stylesheets for the JavaFX UI                                                                                                                                                                                                                                | Paint and decor                                                                                          |
| `test/` | Unit/integration tests, mirrors the `main/` package structure. Test doubles (e.g. `FakeUserDAO`) live here.                                                                                                                                                  | Quality control                                                                                          |

**The flow to remember:** `Controller -> Service -> DAO -> Model`
Controllers never talk to the database directly - they always go through a service. This keeps each layer testable and swappable on its own.

**Why split into so many folders?** Each folder holds code that changes for a different reason. If we swap databases later, only `dao/` changes. If the UI changes, only `controller/` and `fxml/` change. This separation is also what lets five of us work at once without constantly editing the same files.

**A lesson from Sprint 2:** 
Because DAOs are interfaces, changing a method signature (for example `UserDAO.updateRole()`) means updating every implementing class, including test doubles. Check all implementors (grep / Find Usages) before changing a DAO interface, and prefer reusing an existing method (e.g. `findAll()`) over adding a duplicate.
---

## 3. Feature Ownership by Folder

Based on our [Sprint Plan](SprintPlan.md), each person primarily works within their own controller/service/dao files. Shared folders (`model/`, `database/`, `sql/`) require a quick heads-up in chat before editing.
Everyone is also responsible for missing-data and error handling (`US-S04`, `US-S05`) on their own features.

### Corban (M1) - Explorer: Map
- **Primary:** Interactive migration map (`US-E01`)
- **Secondary:** Search & filter (`US-E02`, `US-E03`)
- **Owns:** `controller/MapController.java`, `service/MapService.java`
- **Secondary files:** `controller/SearchController.java`, `service/FilterService.java`
- **Also:** Updated the Migration Map's own dashboard control to use role-based navigation (`US-S06` AC-07).

### Hannah (M2) - Explorer: Species Profile & Sightings
- **Primary:** Species profile & conservation status (`US-E04`, `US-E05`)
- **Secondary:** Log/manage sightings (`US-E06`-`US-E09`)
- **Owns:** `controller/SpeciesProfileController.java`, `service/SpeciesService.java`, `dao/SpeciesDAO.java` and `dao/SqliteSpeciesDAO.java`
- **Secondary files:** `controller/SightingsController.java`, `service/SightingService.java`, `dao/SightingDAO.java` and `dao/SqliteSightingDAO.java`
- **Also:** Led `US-S06` (role-based dashboard navigation): `controller/NavBarController.java`, `service/DashboardRouter.java`. Other members touched navigation code in Sprint 5, announced in chat first.

### Ryan (M3) - Researcher: Environmental Correlation
- **Primary:** Researcher access gating (`US-R01`) and Environmental correlation (`US-R08`)
- **Secondary:** Advanced filtering & comparison (`US-R02`-`US-R07`, `US-R12`)
- **Owns:** `controller/ResearcherToolsController.java`, `service/ResearchRecordFilter.java`, `dao/SqliteEnvironmentalDataDAO.java`
- **Secondary files:** `controller/ComparisonController.java`, `service/ComparisonService.java`
- **Shared reads:** Correlation and comparison read from `migration_records` and `environmental_data`, the same tables as Aditi's timeline. Agree on query changes with Aditi before editing `dao/SqliteMigrationRecordDAO.java`.

### Aditi (M4) - Researcher: Timeline/Alerts + Admin: Species Data
- **Primary:** Migration timeline/history + pattern alerts (`US-R09`, `US-R10`-`US-R11`)
- **Secondary:** Species and migration data management, Admin (`US-A02`,`US-A04`,`US-A05`,`US-A11`)
- **Owns:** `controller/TimelineController.java`, `service/MigrationPatternAnalyzer.java`, `service/WaypointNavigator.java`, `dao/MigrationRecordDAO.java` and `dao/SqliteMigrationRecordDAO.java`
- **Secondary files:** `controller/SpeciesManagementController.java`, `service/integrity/DataIntegrityService.java`
- ✅**Resolved:** This secondary feature touches `dao/SpeciesDAO.java`, which Hannah also owns. Method signatures were agreed before Sprint 4 work started, and any further change to them still needs a heads-up to Hannah.

### Hetvik (M5) - Admin: Auth/RBAC + Dashboard
- **Primary:** Auth, RBAC & user management (`US-S01`-`US-S03`, `US-A06`, `US-A07`) - also leads Sprint 1 database setup
- **Secondary:** Admin dashboard + content/report moderation (`US-A01`, `US-A08`-`US-A10`)
- **Owns:** `controller/LoginController.java`, `service/UserService.java`, `dao/UserDAO.java` and `dao/SqliteUserDAO.java`, `config/`
- **Secondary files:** `controller/AdminDashboardController.java`, `controller/UserManagementController.java`, `service/ReportService.java`, `dao/ReportDAO.java`

### Story coverage check
All 38 user stories have an owner: 
`US-S01`-`US-S03` (M5), `US-S04`/`US-S05` (all, on their own features), `US-S06` (M2-led), `US-E01`-`US-E03` (M1), `US-E04`-`US-E09` (M2), `US-R01`-`US-R08` and `US-R12` (M3), `US-R09`-`US-R11` (M4), `US-A01`, `US-A06`-`US-A10` (M5), `US-A02`-`US-A05` and `US-A11` (M4).
---

## 4. Shared Folders - Flag Before Editing

These folders are used by everyone and changes here can affect the whole team:

- **`model/`** - `Animal`, `Sighting`, `User`, `Species`, `MigrationRecord`, `EnvironmentalData`, `Report`
- **`database/`** - connection setup (owned by Hetvik in Sprint 1, but everyone depends on it)
- **`resources/sql/`** - `schema.sql` and `seed_data.sql` (owned by Hetvik in Sprint 1). Re-run both scripts locally after pulling changes to either file.
- **`dao/` interfaces** - changing a method signature affects every implementing class and test double. Changes to shared interfaces go through a pull request, not a direct merge to main.
- **`controller/NavBarController.java`** - shared navigation used by every screen with a navbar (`US-S06`). Changes affect all three roles, so announce them in chat and re-test role routing.

If you need to add a field to a shared model, change the schema, or change a shared DAO interface, post in the team chat first.

---
