# WildTrack - Release Plan 

**CAB302 Agile Software Engineering - QUT**
**Team size:** 5 · **Total releases:** 3

This plan should be read alongside the [Sprint Plan](SprintPlan.md) (what each sprint delivered), the [User Stories & Acceptance Criteria](UserStories.md) (what "done" means for each story) and the [README](README.md) (the final feature status and story-to-code-to-test links).

---

## Release Overview

| Release | Name | When | Stories closed in this release | Cumulative stories closed |
|---|---|---|---|---|
| Release 1 | Internal Build | End of Sprint 1 (Week 7) | 4 | 4 of 38 |
| Release 2 | MVP | End of Sprint 3 (Week 9) - 50% checkpoint | 9 (plus first pass of `US-S04`) | 13 of 38 |
| Release 3 | Final Release | End of Sprint 6 (Week 12) | 25 (including completion of `US-S04`) | 38 of 38 |

**How the releases were prioritised:** stories were ordered using MoSCoW priority from the Sprint Plan backlog. All 13 **Must** stories are delivered by Release 2, so the MVP is complete before any **Should** or **Could** story is started. Release 3 then adds the Should/Could stories, which are either enhancements on top of the Must features or depend on them.

---

## Release 1 - Internal Build
**When:** End of Sprint 1 (Week 7)
**Stories closed:** `US-S01`, `US-S02`, `US-S03`, `US-R01` (all Must)

### Goal in one sentence:
The app opens, you can log in, and each type of user (Explorer, Researcher, Admin) lands on their own basic screen.

### What's included:
- Login screen that actually works and checks the database (`US-S01`).
- The app knows if you are an Explorer, Researcher, or Admin, and sends you to the right screen (`US-S02`), with session and role handling in place (`US-S03`).
- Researcher-only screen access is gated, so non-Researchers cannot open it (`US-R01`).
- A basic (mostly empty/placeholder) screen for each user type: Explorer, Researcher, Admin.
- Database is set up and connected.
- Groundwork for Release 2 that is not yet a user-facing feature: a Leaflet map that loads with dummy markers, an empty species-profile screen with navigation, and a mock migration dataset (GeoJSON/CSV) drafted to match the schema.

### Why we scoped it this way:
We deliberately left out *every* real feature here - no working map, no real species data, no admin tools. That is on purpose.
Login and role-routing are **blocking dependencies**: nobody can build a "Researcher-only" screen until roles exist, and nobody can show real data until the database connection exists.
Anything else in Sprint 1 would have been built on a foundation that might still change. So the scope is intentionally the *smallest possible thing that unblocks everyone else*.

### What changed to get here (Sprint 1):
- Database schema created (users, species, migration_records, sightings, environmental_data, reports) and SQLite connection wired up. The schema was written first, and later data files were written to conform to it.
- Login screen built and connected to the database (`US-S01`).
- Role detection added so the app sends each user type to a different screen (`US-S02`, `US-S03`).
- Researcher screen added as an empty, role-gated placeholder (`US-R01`).
- Placeholder screens added for Explorer dashboard, Researcher dashboard and Admin dashboard.
- Team agreed on folder structure, Git branching, and coding rules.

### Release criteria (Definition of Done):
The app boots, logs in with seeded accounts, and routes each role to the correct screen. Invalid credentials are rejected.

---

## Release 2 - MVP (Minimum Viable Product)
**When:** End of Sprint 3 (Week 9) - this is also our 50% checkpoint
**Stories closed:** `US-E01`, `US-E04`, `US-E05`, `US-R08`, `US-R09`, `US-R10`, `US-R11`, `US-A06`, `US-A07` (all Must), plus the first pass of `US-S04`
**Must-have status:** all 13 Must stories in the backlog are now closed (Release 1 + Release 2).

### Goal in one sentence:
All three user types can log in and use **one core feature each**, fully working, with curated data and no crashes on empty data.

### What's included:
| Persona | Feature that works |
|---|---|
| Explorer | Interactive map showing migration routes and species (`US-E01`) |
| Explorer | Species profile with basic info, fun facts, and conservation status (`US-E04`, `US-E05`) |
| Researcher | Environmental correlation tool (`US-R08`) |
| Researcher | Migration timeline and migration pattern alerts (`US-R09`, `US-R10`, `US-R11`) |
| Admin | User management and role permissions (`US-A06`, `US-A07`) |
| Whole app | Missing-data handling on the MVP screens, first pass (`US-S04`) |

### Why we scoped it this way:
We picked **exactly one anchor feature per persona** instead of many half-finished ones. This matters because it means we always have *something complete to show*, rather than three personas each 60% done and nothing demoable.
We deliberately pushed search/filter, sighting logging, comparison tools, and species/content management to Release 3 - they are all real features, but they are **enhancements on top of the core feature** for their persona, not things a persona needs to be minimally useful.
For example: Explorers can already see the map and species info without search/filter, filtering just makes it faster to use, so it can be pushed back.

### What changed to get here (Sprints 2-3):
**After Sprint 2:**
- Map now shows real migration routes and species locations from SQLite, with route highlighting on selection (`US-E01`, first pass).
- Species profile shows real basic info and fun facts pulled from the `species` table (`US-E04`).
- Researcher screen lets a user pick a species/dataset and an environmental variable and see them together (`US-R08`, first pass).
- Basic migration timeline built, showing history in date order (`US-R09`, first pass).
- User management screen built: list users, view roles, Admin-only role assignment (`US-A06`).
- *(Placeholder screens from Release 1 are now replaced with actual data.)*

**After Sprint 3 (this release):**
- Map now handles "no data" and "nothing selected" gracefully instead of breaking (`US-E01` fully done, `US-S04` first pass).
- Species profile adds conservation status, with a clear message when that data is missing (`US-E05`, `US-S04`).
- Researcher correlation screen clearly shows when environmental data is missing, and visually separates migration data from environmental data (`US-R08` fully done).
- Notable-pattern detection and an alert list added, where each alert can be opened to show its related migration data (`US-R10`, `US-R11`).
- Role permissions now update access immediately when a role changes, and the full access hierarchy is tested end-to-end (`US-A07` done, `US-S02` verified).
- Whole team ran an end-to-end integration pass: login, then all five MVP features across the three roles.

### Release criteria (Definition of Done):
All 13 Must stories meet their acceptance criteria, and the app is demoable start-to-finish for all three roles.

---

## Release 3 - Final Release
**When:** End of Sprint 6 (Week 12)
**Stories closed:** 25 (see the traceability table below), bringing the total to all 38 user stories.

### Goal in one sentence:
All 10 features (38 user stories) are complete, connected to each other, and the whole app feels like one product instead of five separate parts stuck together.

### What's included (in addition to everything in Release 2):
| Persona | New feature that works |
|---|---|
| Explorer | Search & filter species, by name and region (`US-E02`, `US-E03`) |
| Explorer | Log, edit and track the status of your own sightings (`US-E06`-`US-E09`) |
| Researcher | Advanced filters and comparison views for species/regions/time (`US-R02`-`US-R07`, `US-R12`) |
| Admin | Create, edit and remove species records, and manage migration data (`US-A02`-`US-A05`, `US-A11`) |
| Admin | Full dashboard, plus a queue to review/flag/resolve sightings and reports (`US-A01`, `US-A08`-`US-A10`) |
| Whole app | Role-based dashboard navigation from the "Wildtrack" navbar name (`US-S06`) - added after user testing |
| Whole app | Friendly error messages and "no data" messages everywhere (`US-S04` complete, `US-S05`) |

### Why we scoped it this way:
Everything left for Release 3 falls into two groups: **(1) features that depend on the MVP already existing** (you cannot filter sightings before you can log them, you cannot moderate reports before users can submit them)
and **(2) polish that only makes sense once the app is feature-complete** (consistent error handling and empty-states are hard to get right while features are still changing shape).
Doing them last helps to avoid redoing them once the underlying features changed. `US-S04`/`US-S05` were kept for Sprint 6
so they could be worked on together instead of being added bit by bit. This helped keep the app consistent, so all the screens use the same error style.

### A scope change driven by users (`US-S06`):
At the end of Sprint 4, three users who had not built the app tried it while the team observed. Their main problem was navigation: there was no consistent way back to the dashboard (some pages had a "Back to Dashboard" button, others did not, and the Migration Map was different again). The feedback was written up as `US-S06` with 10 acceptance criteria and added to Sprint 5, bringing the backlog from 37 to 38 stories.
The change touched routing and permissions, so it was tested for all three roles to confirm Explorers still cannot reach Researcher-only features. It is included in Release 3 because it was a small, focused change that did not put any other planned story at risk.

### What changed to get here (Sprints 4-6):
**After Sprint 4:**
- Species search (including partial names) and species/region filters added and wired into the map (`US-E02`, `US-E03`, first pass).
- Sighting-logging form built, with input validation; each sighting is tied to the logged-in user's account (`US-E06`).
- Species/region/time filters added to the Researcher screen, with invalid time ranges rejected (`US-R02`, `US-R03`, `US-R04`).
- Admins can now create and edit species records and manage migration data (`US-A02`, `US-A03`, `US-A05`).
- Basic Admin dashboard built, with navigation to species/user/content management, blocked for non-Admins (`US-A01`).
- User testing session with 3 users; feedback triaged into the Sprint 5 backlog.

**After Sprint 5:**
- Filters can now be combined and cleared, with a "nothing matches" message (`US-E02`, `US-E03` fully done).
- Explorers can review/edit their own sightings and see accepted/flagged status (`US-E07`-`US-E09`).
- Researcher comparison views built for species, regions and time periods, including combined filters (`US-R05`-`US-R07`, `US-R12`).
- Admins can deactivate/remove species after confirmation, with related data kept correct (`US-A04`, `US-A11` first pass).
- Admin review queue built for sightings/reports, with flag/reject/resolve actions (`US-A08`-`US-A10`).
- Clicking the "WildTrack" navbar name opens the dashboard for the user's role from any page, redundant "Back to Dashboard" buttons removed, and the Migration Map's own control now uses the same role-aware routing (`US-S06`).

**After Sprint 6 (this release):**
- Whole app tested end-to-end across all 3 user types and all 10 features, with paired testing (teammates testing each other's work, not their own), including navigation and role-routing.
- Consistent, non-technical error messages applied everywhere; entered data is no longer lost after an error (`US-S05`).
- "No data" handling applied consistently to map, timeline, correlation and comparison screens, and missing data is never treated as zero activity (`US-S04` complete).
- Data integrity double-checked after creating, editing and deactivating species: species, migration and sighting records stay correctly linked (`US-A11` closed).
- Styling, navigation and empty-state messages made consistent across every screen.
- README (feature status table and story-to-code-to-test links), user guide and architecture notes finished.
- Bug list compiled from testing, with the most important bugs fixed first.
- Full demo prepared and rehearsed for all three roles.

### Release criteria (Definition of Done):
All 38 user stories meet their acceptance criteria. Delete/deactivate actions require confirmation and are limited to authorised users. The app works from start to finish for the final demo, and the team completes the final retrospective.

### Why this counts as a release:
This is the version we actually hand in. Everything works together, the app doesn't break when data is missing,
and it can be demoed start-to-finish for all 3 user types without anyone needing to explain or say, "This is still in progress."

---

## Story-to-Release Traceability

Every user story appears in exactly one release (the release in which it is finished). Sprint numbers match the [Sprint Plan](SprintPlan.md).

| Release | Stories | Count |
|---|---|---|
| Release 1 (Sprint 1) | `US-S01`, `US-S02`, `US-S03`, `US-R01` | 4 |
| Release 2 (Sprints 2-3) | `US-E01`, `US-E04`, `US-E05`, `US-R08`, `US-R09`, `US-R10`, `US-R11`, `US-A06`, `US-A07` | 9 |
| Release 3 (Sprints 4-6) | `US-E02`, `US-E03`, `US-E06`-`US-E09`, `US-R02`-`US-R07`, `US-R12`, `US-A01`-`US-A05`, `US-A08`-`US-A11`, `US-S04` (completed), `US-S05`, `US-S06` | 25 |
| **Total** | | **38** |

---

## Quick Summary Table

| Release | End of Sprint | What it proves |
|---|---|---|
| Release 1 | Sprint 1 | The app runs and logs people in correctly |
| Release 2 (MVP) | Sprint 3 | Each user type has one real, working feature, and all Must stories are done |
| Release 3 (Final) | Sprint 6 | All 38 stories work together, polished, informed by user testing, and demo-ready |

---
