
# Setup

### Requirements

- Java 17
- Maven 3.9 or later
- SQLite support through the project dependency `org.xerial:sqlite-jdbc`
- Optional: DB Browser for SQLite or the `sqlite3` command-line tool for inspecting the local database

### Install Dependencies
From the project root, run:

```bash
mvn clean install
```

This downloads dependencies, compiles the application and runs the test suite.

## Run Instructions
Start the JavaFX application with:

```bash
mvn javafx:run
```

The application opens the Wildtrack login screen.

### Test Accounts
Seeded test accounts use the following password:

```text
Password123!
```

| Username | Role | Notes |
|---|---|---|
| `admin_bob` | Admin | Full access |
| `dr_asha` | Researcher | Researcher tools plus Explorer features |
| `explorer_jess` | Explorer | Has verified and pending sightings |
| `explorer_marco` | Explorer | Has verified, flagged and rejected sightings |
| `explorer_priya` | Explorer | No sightings, useful for empty-state testing |
| `explorer_casey` | Explorer | Deactivated account |

## Test Instructions
Run the automated tests with:

```bash
mvn test
```

Current test coverage includes controller and service tests for login, maps, species, sightings, users, migration analysis and waypoint navigation.

## Database Setup
Wildtrack uses a local SQLite database:

```text
data/wildtrack.db
```

This file is local to each developer and should not be committed.

The shared database scripts are stored in:

```text
src/main/resources/com/wildtrack/sql/schema.sql
src/main/resources/com/wildtrack/sql/seed_data.sql
```

To create or refresh the local database:

1. Create the `data/` folder if it does not already exist.
2. Run `schema.sql` against `data/wildtrack.db`.
3. Run `seed_data.sql` against `data/wildtrack.db`.
4. Re-run both scripts after pulling changes if the schema or seed data has changed.

The seed data intentionally includes missing or unusual records so the team can test empty states, missing conservation data, unavailable environmental data, deactivated species, migration alerts and sighting review statuses.

## Feature Status

| Area | Feature                                          | Stories                                | Status      |
|---|--------------------------------------------------|----------------------------------------|-------------|
| Authentication | Login, roles and access hierarchy                | `US-S01`, `US-S02`, `US-S03`           | Implemented |
| Explorer | Interactive migration map                        | `US-E01`                               | Implemented |
| Explorer | Species search and filters                       | `US-E02`, `US-E03`                     | Implemented |
| Explorer | Species profile and conservation status          | `US-E04`, `US-E05`                     | Implemented |
| Explorer | Log, edit and track sightings                    | `US-E06`-`US-E09`                      | Implemented |
| Researcher | Environmental correlation                        | `US-R08`                               | Implemented |
| Researcher | Migration timeline and alerts                    | `US-R09`, `US-R10`, `US-R11`           | Implemented |
| Researcher | Advanced filters and comparison views            | `US-R02`-`US-R07`, `US-R12`            | Implemented |
| Admin | Admin dashboard                                  | `US-A01`                               | Implemented |
| Admin | Species data management                          | `US-A02`, `US-A03`, `US-A04`, `US-A11` | Implemented |
| Admin | User management and role assignment              | `US-A06`, `US-A07`                     | Implemented |
| Admin | Content/report moderation                        | `US-A08`, `US-A09`, `US-A10`           | Implemented |
| Whole app | Missing-data handling and friendly errors        | `US-S04`, `US-S05`                     | Implemented |
| Whole app | Role-based Dashboard Navigation (feedback based) | `US-S06`                               | Implemented |

## Story, Code and Test Links

| Story                        | Feature                                 | Main code                                                                                                                                                                                                                                                                              | Tests                                                                                                                                                                                                                                                                                                                                                                                                                                          |
|------------------------------|-----------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `US-S01`-`US-S03`            | Login and role-based access             | `src/main/java/com/wildtrack/controller/LoginController.java`, `src/main/java/com/wildtrack/service/UserService.java`, `src/main/java/com/wildtrack/dao/SqliteUserDAO.java`                                                                                                            | `src/test/java/com/wildtrack/controller/LoginControllerTest.java`, `src/test/java/com/wildtrack/service/UserServiceTest.java`                                                                                                                                                                                                                                                                                                                  |
| `US-E01`                     | Interactive migration map               | `src/main/java/com/wildtrack/controller/MapController.java`, `src/main/java/com/wildtrack/service/MapService.java`                                                                                                                                                                     | `src/test/java/com/wildtrack/controller/MapControllerTest.java`, `src/test/java/com/wildtrack/service/MapServiceTest.java`                                                                                                                                                                                                                                                                                                                     |
| `US-E04`, `US-E05`           | Species profile and conservation status | `src/main/java/com/wildtrack/controller/SpeciesProfileController.java`, `src/main/java/com/wildtrack/service/SpeciesService.java`, `src/main/java/com/wildtrack/dao/SqliteSpeciesDAO.java`                                                                                             | `src/test/java/com/wildtrack/service/SpeciesServiceTest.java`                                                                                                                                                                                                                                                                                                                                                                                  |
| `US-E06`-`US-E09`            | Explorer sightings                      | `src/main/java/com/wildtrack/controller/SightingsController.java`, `src/main/java/com/wildtrack/service/SightingService.java`, `src/main/java/com/wildtrack/dao/SqliteSightingDAO.java`                                                                                                | `src/test/java/com/wildtrack/service/SightingServiceTest.java`                                                                                                                                                                                                                                                                                                                                                                                 |
| `US-R08`                     | Environmental correlation               | `src/main/java/com/wildtrack/controller/ResearcherToolsController.java`, `src/main/java/com/wildtrack/dao/SqliteEnvironmentalDataDAO.java`                                                                                                                                             | `src/test/java/com/wildtrack/service/ResearchRecordFilterTest.java`                                                                                                                                                                                                                                                                                                                                                                            |
| `US-R09`-`US-R11`            | Timeline and migration alerts           | `src/main/java/com/wildtrack/controller/TimelineController.java`, `src/main/java/com/wildtrack/service/MigrationPatternAnalyzer.java`, `src/main/java/com/wildtrack/dao/SqliteMigrationRecordDAO.java`                                                                                 | `src/test/java/com/wildtrack/service/MigrationPatternAnalyzerTest.java`                                                                                                                                                                                                                                                                                                                                                                        |
| `US-A01`, `US-A06`, `US-A07` | Admin dashboard and user management     | `src/main/java/com/wildtrack/controller/AdminDashboardController.java`, `src/main/java/com/wildtrack/controller/UserManagementController.java`, `src/main/java/com/wildtrack/service/UserService.java`                                                                                 | `src/test/java/com/wildtrack/service/UserServiceTest.java`                                                                                                                                                                                                                                                                                                                                                                                     |
| `US-S04`, `US-S05`           | Missing data and error handling         | `src/main/java/com/wildtrack/controller/SpeciesManagementController.java`, `src/main/java/com/wildtrack/service/MigrationPatternAnalyzer.java`, `src/main/java/com/wildtrack/service/integrity/DataIntegrityService.java`, `src/main/java/com/wildtrack/dao/DataAccessException.java`, | `src/test/java/com/wildtrack/service/SpeciesServiceTest.java`, `src/test/java/com/wildtrack/service/SpeciesServiceDuplicateNameTest.java`, `src/test/java/com/wildtrack/service/SpeciesServiceDeactivationTest.java`, `src/test/java/com/wildtrack/service/MigrationPatternAnalyzerTest.java`, `src/test/java/com/wildtrack/service/integrity/DataIntegrityServiceTest.java`, `src/test/java/com/wildtrack/service/WaypointNavigatorTest.java` |
| `US-S06`                     | Role-based dashboard navigation         | `src/main/java/com/wildtrack/controller/NavBarController.java`                                                                                                                                                                                                                         | `src/test/java/com/wildtrack/service/DashboardRouterTest.java`                                                                                                                                                                                                                                                                                                                                                                                 |

