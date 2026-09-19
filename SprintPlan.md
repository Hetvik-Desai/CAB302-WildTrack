# WildTrack - Sprint Plan (Weeks 7 to 12)

**CAB302 Agile Software Engineering - QUT**
**Team size:** 5 · **Sprint length:** 1 week · **Total sprints:** 6 (Week 7 - Week 12)

---

## 0. Basic Project Decisions
| Area | Decision |
|---|---|
| Backend | Java, without a large framework. |
| Frontend | JavaFX desktop application using FXML, Controllers and the MVC pattern. |
| Database | SQLite, connected using JDBC. |
| Sprint schedule | Each sprint lasts 1 week. Start with planning on Monday, have short daily standups, and finish with a review and retrospective. |

---
## 1. Product Backlog

Priority uses MoSCoW (**Must** = required for a passing MVP / graded checkpoint, **Should** = expected for full marks, **Could** = enhances the story but the app is functional without it).
Estimates are story points representing relative effort. Status reflects real progress as of now (end of Sprint 3).

### Cross-cutting (Auth, RBAC, error/data handling)

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-S01 | Login authenticates against DB | Must | 3 | 1 | M5 |  Done |
| US-S02 | Route user to correct role dashboard | Must | 3 | 1 | M5 |  Done |
| US-S03 | Session/role persists correctly | Must | 2 | 1 | M5 |  Done |
| US-S04 | Handle missing/empty data gracefully | Should | 3 | 3 & 6 | All (own feature) |  Partial - core screens done Sprint 3, final sweep in Sprint 6 |
| US-S05 | Handle app errors without technical detail leaking to user | Should | 3 | 6 | All (own feature) |  Planned |

### Explorer

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-E01 | Interactive migration map with route highlighting | Must | 8 | 2-3 | M1 |  Done |
| US-E02 | Search species (partial name match) | Should | 5 | 4-5 | M1 |  Planned |
| US-E03 | Filter map by region | Should | 5 | 4-5 | M1 |  Planned |
| US-E04 | Species profile with fun facts | Must | 5 | 2 | M2 |  Done |
| US-E05 | Conservation status on profile | Must | 3 | 3 | M2 |  Done |
| US-E06 | Log a sighting (with validation) | Should | 5 | 4 | M2 |  Planned |
| US-E07 | Review own sightings | Should | 3 | 5 | M2 |  Planned |
| US-E08 | Edit own sightings | Should | 3 | 5 | M2 |  Planned |
| US-E09 | Sighting accepted/flagged status feedback | Could | 2 | 5 | M2 |  Planned (fallback candidate) |

### Researcher

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-R01 | Researcher-only screen access gating | Must | 2 | 1 | M3 |  Done |
| US-R02 | Filter by species | Should | 3 | 4 | M3 |  Planned |
| US-R03 | Filter by region | Should | 3 | 4 | M3 |  Planned |
| US-R04 | Filter by time period | Should | 3 | 4 | M3 |  Planned |
| US-R05 | Compare across species | Should | 5 | 5 | M3 |  Planned |
| US-R06 | Compare across regions | Should | 5 | 5 | M3 |  Planned |
| US-R07 | Compare across time periods | Could | 5 | 5 | M3 |  Planned (fallback candidate) |
| US-R08 | Environmental correlation tool | Must | 8 | 2-3 | M3 |  Done |
| US-R09 | Migration timeline/history view | Must | 5 | 2 | M4 |  Done |
| US-R10 | Detect notable migration pattern changes | Must | 5 | 3 | M4 |  Done |
| US-R11 | Alert list linked back to underlying data | Must | 3 | 3 | M4 |  Done |
| US-R12 | Combined filters across comparison views | Could | 5 | 5 | M3 |  Planned (fallback candidate) |

### Admin

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-A01 | Admin dashboard shell + navigation | Should | 3 | 4 | M5 |  Planned |
| US-A02 | Create species record | Should | 3 | 4 | M4 |  Planned |
| US-A03 | Edit species record | Should | 3 | 4 | M4 |  Planned |
| US-A04 | Deactivate/remove species (with confirmation) | Should | 3 | 5 | M4 |  Planned |
| US-A05 | Manage migration data so it stays accurate/up to date | Should | 5 | 4 | M4 | Planned |
| US-A06 | List users + assigned roles | Must | 5 | 2 | M5 |  Done |
| US-A07 | Admin-gated role assignment | Must | 3 | 3 | M5 |  Done |
| US-A08 | Review sighting/report queue | Should | 5 | 5 | M5 |  Planned |
| US-A09 | Flag/reject content | Should | 3 | 5 | M5 |  Planned |
| US-A10 | Resolve reports | Could | 3 | 5 | M5 |  Planned (fallback candidate) |
| US-A11 | Data integrity across species/migration/sighting links | Should | 3 | 5 & 6 | M4 |  Planned |


---


## 2. Sprint-by-Sprint Plan

### Sprint 1 - Week 7: Project Setup - COMPLETE
**Sprint Goal:** Get the basic JavaFX app running with login, different screens for each user type, and a working SQLite database. This will be the base for the rest of the app.

| Member | Planned | Actual outcome |
|---|---|---|
| M5 (led) | DB schema, SQLite connection, login (`US-S01`), role routing (`US-S02`, `US-S03`) | Done. Schema covers users, species, migration_records, sightings, environmental_data, reports. `PRAGMA foreign_keys = ON` set explicitly (not on by default in SQLite). |
| M1 | WebView + Leaflet map loads with dummy markers | Done |
| M2 | Empty species-profile screen + nav stub | Done |
| M3 | Empty Researcher screen, role-gated (`US-R01`) | Done |
| M4 | Mock migration dataset drafted (GeoJSON/CSV) | Done |
| All | Folder structure, Git branching, coding conventions agreed | Done |

**Sprint outcome:** All Sprint 1 stories (`US-S01`-`US-S03`, `US-R01`) closed. App boots, logs in, routes by role.

**Retrospective:**
- *What went well:* Schema-first approach worked - downstream data was written to conform to the schema rather than the schema being reverse-engineered from the data, which avoided rework.
- *What was tricky:* Establishing a clean layered contract early (Controller - Service - DAO - Model) took longer than expected but paid off from Sprint 2 onward.
- *Action carried into Sprint 2:* Confirm branch-naming convention as a team before more people are branching simultaneously.

---

### Sprint 2 - Week 8: Main Features - Part 1 - COMPLETE
**Sprint Goal:** Get the first working version of each main feature.

| Member | Planned | Actual outcome                                                                                                                                                                                                                            |
|---|---|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| M1 | Map markers from SQLite, route highlighting | Done                                                                                                                                                                                                                                      |
| M2 | Species profile pulling from `species` table (`US-E04`) | Done                                                                                                                                                                                                                                      |
| M3 | Environmental correlation view (`US-R08`, first pass) | Done                                                                                                                                                                                                                                      |
| M4 | Migration timeline view (`US-R09`, first pass) | Done                                                                                                                                                                                                                                      |
| M5 | User management screen - list users, Admin-gated role assignment (`US-A06`, `US-A07`) | Done. `findAll()` and role-update logic already existed in `SqliteUserDAO`. the real change was narrowing `updateRole()`'s return type from `void` to `boolean` so the caller can detect an invalid user ID rather than failing silently. |

**Sprint outcome:** `US-E04`, `US-R09` (first pass), `US-A06` closed. `US-R08` and `US-R09` carried polish into Sprint 3 as planned.

**Retrospective:**
- *What went well:* Reusing the existing `findAll()` method instead of adding a duplicate (`getAllUsers()`) kept the DAO interface clean.
- *What was tricky:* Changing `UserDAO.updateRole()`'s signature meant tracing every implementing class (including a `FakeUserDAO` test double in `LoginControllerTest`) - a reminder that interface changes ripple further than they first appear to.

---

### Sprint 3 - Week 9: Finish Main Features - COMPLETE
**Sprint Goal:** Finish the five main features and connect them into one app that can be demonstrated. This is the 50% checkpoint.

| Member | Planned                                                                                                | Actual outcome |
|---|--------------------------------------------------------------------------------------------------------|---|
| M1 | No-data states for map, empty-selection handling (`US-E01` AC, `US-S04`)                               | Done |
| M2 | Conservation status added to profile, missing-data handling (`US-E05`, `US-S04`)                       | Done |
| M3 | Missing environmental-data messaging, migration vs. environmental data visually distinct (`US-R08` AC) | Done |
| M4 | Notable-change detection + alert list, linked to source data (`US-R10`, `US-R11`)                      | Done |
| M5 | Role changes take effect immediately, unauthorised access denied everywhere (`US-A07` AC, `US-S02`)    | Done |
| All | End-to-end integration pass across all 3 personas                                                      | Done |

**Sprint outcome - checkpoint evidence:**
- 14 Must-have stories closed (`US-S01`-`US-S03`, `US-R01`, `US-E01`, `US-E04`, `US-E05`, `US-R08`, `US-R09`, `US-R10`, `US-R11`, `US-A06`, `US-A07`)
- App is demoable start-to-finish for all three roles

**Retrospective:**
- *What went well:* Because primaries were chosen as each persona's "anchor" feature back in Sprint 1 planning, the Sprint 3 demo genuinely showed a coherent app rather than five disconnected screens.
- *What was tricky:* Researcher-side stories (`US-R08`-`US-R11`) needed the most cross-checking, since correlation and timeline both read from `migration_records` and `environmental_data` - worth watching for the same overlap risk with `US-R02`-`US-R07` in Sprint 4-5.

---

### Sprint 4 - Week 10: Remaining Features - Part 1
**Sprint Goal:** Start the second set of features.

| Member | Tasks | Stories                      |
|---|---|------------------------------|
| M1 | Build species search, including partial names, and species/region filters. Connect these filters to the map. | `US-E02`, `US-E03`           |
| M2 | Build the form for logging an animal sighting and check that the entered information is valid. | `US-E06`                     |
| M3 | Add species, region and time filters to the Researcher screen. | `US-R02`, `US-R03`, `US-R04` |
| M4 | Allow Admins to create and edit species records. | `US-A02`, `US-A03`, `US-A05` |
| M5 | Build the basic Admin dashboard and add navigation to species, user and content management. | `US-A01`                     |

**Definition of Done:** The main use case for each new feature works, and invalid input is rejected with clear feedback.

---

### Sprint 5 - Week 11: Finish Remaining Features
**Sprint Goal:** Finish the remaining features and spend extra time on the Researcher comparison tools, which are one of the more difficult parts of the app.

| Member | Tasks | Stories |
|---|---|---|
| M1 | Allow users to combine species and region filters, clear the filters, and see a message when nothing matches. | `US-E02`, `US-E03` (AC completion) |
| M2 | Allow Explorers to review and edit their own sightings and see whether a sighting was accepted or flagged. | `US-E07`, `US-E08`, `US-E09` |
| M3 | Build comparison views for species, regions and time periods, including combined filters.| `US-R05`, `US-R06`, `US-R07`, `US-R12` |
| M4 | Allow Admins to deactivate or remove species after confirmation and check that related data stays correct. | `US-A04`, `US-A11` |
| M5 | Build a queue for Admins to review sightings and reports. Admins can flag, reject or resolve them. | `US-A08`, `US-A09`, `US-A10` |

**Definition of Done:** All planned features for this stage meet their acceptance criteria. Actions that delete or deactivate data require confirmation and are only available to authorized users.

### Sprint 6 - Week 12: Testing, Fixes & Demo
**Sprint Goal:** Make sure the whole app works together smoothly, rather than feeling like five separate pieces.

| Focus | Tasks | Owner |
|---|---|---|
| Cross-feature testing | Test the complete app using all 3 user types and all 10 features. | All (paired testing - test a teammate's feature, not your own) |
| Error handling | Apply `US-S05` throughout the app: show useful error messages, avoid losing entered information after an error, and do not show technical error details to users. | All, on own features |
| Missing-data handling | Apply `US-S04` to the map, timeline, correlation and comparison screens. | M1, M3, M4 |
| Data integrity | Do a final check that species, migration and sighting records are still correctly connected after creating, editing or removing data. | M4 |
| UI polish | Make the styling, navigation and empty messages consistent across the app. | All |
| Documentation | Finish the README, basic user guide and architecture notes. | Whole team, ~1 person coordinating |
| Demo prep | Prepare and practise a demo that shows all 3 user types. | All |
| Bug bash | Create a list of bugs found during testing and fix the most important ones first. | All |

**Definition of Done:** All 37 user stories, or the agreed simplified set, meet their acceptance criteria. The app works from start to finish for the final demo, and the team completes the final retrospective.
