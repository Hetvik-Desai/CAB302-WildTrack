# Setting up the local wildtrack.db

## SQlite3
If `sqlite3` CLI is not installed?
Use DB Browser for SQLite, or run both files through `DatabaseInitializer`/`ConnectionManager` class on app startup (execute `schema.sql` then `seed_data.sql` as a script against the connection).

`data/wildtrack.db` is git-ignored - everyone generates their own copy locally, so run these two scripts after every `git pull` if the schema or seed data changed.

## Test logins
Every seeded account uses the same password: `Password123!`

| Username         | Role | Notes                                                                                 |
|------------------|---|---------------------------------------------------------------------------------------|
| `admin_bob`      | ADMIN |                                                                                       |
| `dr_asha`        | RESEARCHER |                                                                                       |
| `explorer_jess`  | EXPLORER | has sightings: 1 verified, 1 pending, 1 verified                                      |
| `explorer_marco` | EXPLORER | has sightings: 1 verified, 1 flagged, 1 rejected                                      |
| `explorer_priya` | EXPLORER | **zero sightings** - use for testing the "no sightings yet" empty state (US-E07)      |
| `explorer_casey` | EXPLORER | **deactivated account** (`is_active = 0`) - use for testing disabled-account handling |

## What is seed data and why ?
The data is designed in a way to test, several user stories which are specifically about handling *missing* or *incomplete* data, so the seed data includes deliberate gaps:

- **Grey Wolf** has `conservation_status = NULL` = test US-E05 ("clearly indicated when unavailable")
- **Snowy Owl** has `description`/`fun_facts = NULL` = test US-E04 ("don't fabricate missing info")
- **Loggerhead Turtle** has zero `migration_records` = test US-S04 empty-state on the map/timeline
- **Passenger Pigeon** is `is_active = 0` = test US-A04 (deactivated species shouldn't appear as active, but its 1 historical migration record should stay linked correctly)
- **Rocky Mountains / Yellowstone** (Grey Wolf) and **Arctic Tundra / Northern Plains** (Snowy Owl) have no matching rows in `environmental_data` = test the "environmental data unavailable" message in US-R08
- **Monarch Butterfly** has 2 years of migration data where the 2024 arrival in Mexico is 3 weeks later than 2023 = use this as the "notable pattern change" for US-R10/US-R11 alert logic
- **Arctic Tern** and **Humpback Whale** each have 2 full years of records = use these for period comparisons (US-R07) and historical views (US-R09)
- Sightings cover all four statuses (`PENDING`, `VERIFIED`, `FLAGGED`, `REJECTED`) across two different explorers, so ownership rules (US-E08 - can't edit someone else's sighting) can actually be tested
- `reports` includes one `OPEN`, one `RESOLVED`, and one with `reported_by_user_id = NULL` (system/anonymous-style report) for US-A09

