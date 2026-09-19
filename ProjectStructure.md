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
│   │   └── resources/com/wildtrack/
│   │       ├── fxml/
│   │       ├── sql/
│   │       └── css/
│   └── test/
└── .gitignore
```

## 2. What Each Folder Is For

| Folder | What lives here | Simple analogy |
|---|---|---|
| `pom.xml` | Maven build file - lists dependencies (JavaFX, SQLite JDBC, JUnit) | The shopping list for the project |
| `data/wildtrack.db` | Your local SQLite database file. Never committed - everyone generates their own from the schema scripts | Your personal copy of the pantry |
| `App.java` | The entry point - launches the app | The front door |
| `config/` | App-wide settings: DB config, role/persona routing rules | The kitchen's ground rules |
| `controller/` | Handles UI events (clicks, form input). One controller per screen, paired with an FXML file | The waiter - takes requests, brings back results |
| `service/` | Business logic and decision-making (e.g. "should this trigger a migration alert?") | The recipes |
| `dao/` | The ONLY place that talks directly to SQLite (raw SQL lives here) | The person who fetches ingredients from the fridge |
| `database/` | Opens/closes the SQLite connection, runs schema setup | The fridge itself |
| `model/` | Plain data classes: `Animal`, `Sighting`, `User`, `Species`, etc. No logic, just data | The ingredients |
| `fxml/` | JavaFX screen layouts (XML). Pairs 1:1 with a controller | The blueprint for each screen |
| `sql/` | Scripts to create tables + seed mock data. Everyone runs these locally to build their own `wildtrack.db` | The recipe book (shared, not the actual food) |
| `css/` | Stylesheets for the JavaFX UI | Paint and decor |
| `test/` | Unit/integration tests, mirrors the `main/` package structure | Quality control |

**The flow to remember:** `Controller -> Service -> DAO -> Model`
Controllers never talk to the database directly - they always go through a service. This keeps each layer testable and swappable on its own.

**Why split into so many folders?** Each folder holds code that changes for a different reason. If we swap databases later, only `dao/` changes. If the UI changes, only `controller/` and `fxml/` change. This separation is also what lets five of us work at once without constantly editing the same files.

---

## 3. Feature Ownership by Folder

Based on our [Sprint Plan](SprintPlan.md), each person primarily works within their own controller/service/dao files. Shared folders (`model/`, `database/`, `sql/`) require a quick heads-up in chat before editing.

### Corban (M1) - Explorer: Map
- **Primary:** Interactive migration map (`US-E01`)
- **Secondary:** Search & filter (`US-E02`, `US-E03`)
- **Owns:** `controller/MapController.java`, `service/MapService.java`
- **Secondary files:** `controller/SearchController.java`, `service/FilterService.java`

### Hannah (M2) - Explorer: Species Profile & Sightings
- **Primary:** Species profile & conservation status (`US-E04`, `US-E05`)
- **Secondary:** Log/manage sightings (`US-E06`-`US-E09`)
- **Owns:** `controller/SpeciesProfileController.java`, `service/SpeciesService.java`, `dao/SpeciesDAO.java`
- **Secondary files:** `controller/SightingController.java`, `service/SightingService.java`, `dao/SightingDAO.java`

### Ryan (M3) - Researcher: Environmental Correlation
- **Primary:** Environmental correlation (`US-R08`)
- **Secondary:** Advanced filtering & comparison (`US-R02`-`US-R07`, `US-R12`)
- **Owns:** `controller/CorrelationController.java`, `service/EnvironmentalService.java`, `dao/EnvironmentalDataDAO.java`
- **Secondary files:** `controller/ComparisonController.java`, `service/ComparisonService.java`

### Aditi (M4) - Researcher: Timeline/Alerts + Admin: Species Data
- **Primary:** Migration timeline/history + pattern alerts (`US-R01`, `US-R09`-`US-R11`)
- **Secondary:** Species data management, Admin (`US-A02`-`US-A04`, `US-A11`)
- **Owns:** `controller/TimelineController.java`, `service/MigrationPatternAnalyzer.java`, `dao/MigrationRecordDAO.java`
- **Secondary files:** `controller/AdminSpeciesController.java`
- ⚠️ **Note:** This secondary feature touches `dao/SpeciesDAO.java`, which Hannah also owns. Sync on method signatures before Sprint 4.

### Hetvik (M5) - Admin: Auth/RBAC + Dashboard
- **Primary:** Auth, RBAC & user management (`US-S01`-`US-S03`, `US-A06`, `US-A07`) - also leads Sprint 1 database setup
- **Secondary:** Admin dashboard + content/report moderation (`US-A01`, `US-A08`-`US-A10`)
- **Owns:** `controller/LoginController.java`, `service/UserService.java`, `dao/UserDAO.java`, `config/`
- **Secondary files:** `controller/AdminDashboardController.java`, `service/ReportService.java`, `dao/ReportDAO.java`

---

## 4. Shared Folders - Flag Before Editing

These folders are used by everyone and changes here can affect the whole team:

- **`model/`** - `Animal`, `Sighting`, `User`, `Species`, `EnvironmentalData`, `Report`
- **`database/`** - connection setup (owned by Hetvik in Sprint 1, but everyone depends on it)
- **`resources/sql/`** - schema + seed scripts (owned by Hetvik in Sprint 1)

If you need to add a field to a shared model or change the schema, post in the team chat first.

---
