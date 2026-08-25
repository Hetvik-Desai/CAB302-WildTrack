# WildTrack — Sprint Plan (Weeks 7–12)

**CAB302 Agile Software Engineering — QUT**
**Team size:** 5 · **Sprint length:** 1 week · **Total sprints:** 6 (Week 7 → Week 12)

---

## 0. Basic Project Decisions

| Area | Decision |
|---|---|
| Backend | Java, without a large framework. We will use service and DAO classes inside the JavaFX app. |
| Frontend | JavaFX desktop application using FXML, Controllers and the MVC pattern. |
| Database | SQLite, connected using JDBC. |
| Mapping | JavaFX `WebView` showing a local Leaflet.js map using mock GeoJSON data. If the team has already chosen another map approach, use that instead. |
| Data | Use prepared/mock data for species, migration routes and environmental information. Store it in SQLite when the app starts. Connecting to live Movebank/GBIF data is a **stretch goal**, not part of the MVP. |
| Sprint schedule | Each sprint lasts 1 week. Start with planning on Monday, have short daily standups, and finish with a review and retrospective. |

---

## 1. Feature Assignment

Each team member is mainly responsible for features related to one user type. This helps reduce merge conflicts and makes ownership clear. Each feature is linked to the user stories from the backlog.

| Member | Persona focus | Primary feature (Sprints 2–3) | Secondary feature (Sprints 4–5) |
|---|---|---|---|
| **M1** | Explorer | Interactive migration map — `US-E01` | Search & filter — `US-E02`, `US-E03` |
| **M2** | Explorer | Species profile & conservation status — `US-E04`, `US-E05` | Log/manage sightings — `US-E06`–`US-E09` |
| **M3** | Researcher | Environmental correlation — `US-R08` | Advanced filtering & comparison — `US-R02`–`US-R07`, `US-R12` |
| **M4** | Researcher | Migration timeline/history + pattern alerts — `US-R01`, `US-R09`–`US-R11` | Species data management (Admin) — `US-A02`–`US-A04`, `US-A11` |
| **M5** | Admin | Auth, RBAC & user management — `US-S01`–`US-S03`, `US-A06`, `US-A07` | Admin dashboard + content/report moderation — `US-A01`, `US-A08`–`US-A10` |

**Why we split the work this way:** each primary feature is an important part of its user type. For example, Explorers need the map, Researchers need analysis tools, and Admins need working accounts and permissions. Having these main features working by Week 9 means we can demonstrate a working version of the whole app.

`US-S04` (handle missing data) and `US-S05` (handle app errors) apply to the whole application. Each person should handle these issues in their own feature, followed by a final check in Sprint 6.

---

## 2. Sprint-by-Sprint Plan

### Sprint 1 — Week 7: Project Setup
**Sprint Goal:** Get the basic JavaFX app running with login, different screens for each user type, and a working SQLite database. This will be the base for the rest of the app.

| Member | Tasks |
|---|---|
| M5 (leads) | Design the database tables (users, species, migration_records, sightings, environmental_data, reports); set up the SQLite connection and basic DAO classes; build the login screen and authentication (`US-S01`) and handle user roles after login (`US-S02`, `US-S03`) |
| M1 | Set up the WebView and local Leaflet.js map. Make sure the map can load, move and zoom using test markers. |
| M2 | Build a basic species-profile screen in FXML and add simple navigation to it. |
| M3 | Build a basic researcher-tools screen and make sure only Researchers can open it. |
| M4 | Prepare sample migration data containing species, routes and dates. Save it as GeoJSON/CSV so it can later be added to SQLite. |
| All | Agree on the project folder/package structure, Git branching approach and basic coding rules. |

**Backlog items:** `US-S01`, `US-S02`, `US-S03`
**Definition of Done:** The app starts, login works using SQLite, and each user type reaches its own basic dashboard. The team has also agreed on the project structure and coding approach.
**Team activities:** Sprint planning on Monday, a short daily standup, and a Friday review and retrospective.

---

### Sprint 2 — Week 8: Main Features — Part 1
**Sprint Goal:** Get the first working version of each main feature.

| Member | Tasks | Stories |
|---|---|---|
| M1 | Show migration routes and species locations on the map using SQLite data. Selecting a species should highlight its route, and the map should still be easy to move and zoom. | `US-E01` |
| M2 | Build the species profile showing basic information and fun facts. Get the information from the `species` table. | `US-E04` |
| M3 | Build a screen where a Researcher can choose a species/data set and an environmental variable, then see the two sets of information together. | `US-R08` |
| M4 | Build a basic timeline showing the migration history of a species in date order. | part of `US-R09` |
| M5 | Build user management screen: list users, view assigned roles; role-assignment action (`US-A07`) gated to Admin only | `US-A06`, `US-A07` |

**Definition of Done:** Each feature works on its own and gets its data from SQLite instead of hardcoded values. Empty and no-data messages should also start being added now.
**Team activities:** Daily standups and a Friday review and retrospective. Discuss any feature that may not be finished before Sprint 3.

---

### Sprint 3 — Week 9: Finish Main Features — **50% CHECKPOINT**
**Sprint Goal:** Finish the five main features and connect them into one app that can be demonstrated. This is the 50% checkpoint.

| Member | Tasks | Stories |
|---|---|---|
| M1 | Add clear "no data available" messages to the map and handle cases where no species is selected. | `US-E01` (AC completion), `US-S04` |
| M2 | Add conservation status to the species profile and clearly explain when conservation information is missing. | `US-E05`, `US-S04` |
| M3 | Show a clear message when environmental data is missing. Make migration data and environmental data easy to tell apart. | `US-R08` (AC completion) |
| M4 | Add logic to find important changes in migration patterns and show them in an alert list (`US-R10`, `US-R11`); let the user open the migration data related to an alert | `US-R10`, `US-R11` |
| M5 | Make sure changing a user's role immediately changes what they can access. Test that users cannot open screens they are not allowed to use. | `US-A06`, `US-A07` (AC completion), `US-S02` |
| All | Test the full flow from login through all five main screens. Make sure navigation works correctly. | — |

**Definition of Done / 50% checkpoint:**
- All 5 main features meet their acceptance criteria
- Login and role permissions work on every screen
- The app can be demonstrated from start to finish for all 3 user types
- About half of the planned user stories are completed, including the main features and login/role stories

**Team activities:** Use the sprint review as the checkpoint demo and show all three user types. In the retrospective, discuss anything that is slowing the team down.

---

### Sprint 4 — Week 10: Remaining Features — Part 1
**Sprint Goal:** Start the second set of features. Be careful when working on shared database tables such as `sightings`, because more than one person may need to change them.

| Member | Tasks | Stories |
|---|---|---|
| M1 | Build species search, including partial names, and species/region filters. Connect these filters to the map. | `US-E02`, `US-E03` |
| M2 | Build the form for logging an animal sighting and check that the entered information is valid. | `US-E06` |
| M3 | Add species, region and time filters to the Researcher screen. | `US-R02`, `US-R03`, `US-R04` |
| M4 | Allow Admins to create and edit species records. | `US-A02`, `US-A03` |
| M5 | Build the basic Admin dashboard and add navigation to species, user and content management. | `US-A01` |

**Definition of Done:** The main use case for each new feature works, and invalid input is rejected with clear feedback.

---

### Sprint 5 — Week 11: Finish Remaining Features
**Sprint Goal:** Finish the remaining features and spend extra time on the Researcher comparison tools, which are one of the more difficult parts of the app.

| Member | Tasks | Stories |
|---|---|---|
| M1 | Allow users to combine species and region filters, clear the filters, and see a message when nothing matches. | `US-E02`, `US-E03` (AC completion) |
| M2 | Allow Explorers to review and edit their own sightings and see whether a sighting was accepted or flagged. | `US-E07`, `US-E08`, `US-E09` |
| M3 | Build comparison views for species, regions and time periods, including combined filters. (`US-R12`) | `US-R05`, `US-R06`, `US-R07`, `US-R12` |
| M4 | Allow Admins to deactivate or remove species after confirmation and check that related data stays correct. | `US-A04`, `US-A11` |
| M5 | Build a queue for Admins to review sightings and reports. Admins can flag, reject or resolve them. | `US-A08`, `US-A09`, `US-A10` |

**Definition of Done:** All planned features for this stage meet their acceptance criteria. Actions that delete or deactivate data require confirmation and are only available to authorised users.

**If the team falls behind:** Finish the acceptance criteria of features that are already started before adding new features. A smaller number of working features is better than many unfinished features. If time is limited, `US-E09`, `US-R07` and `US-A10` can be implemented in a simpler form.

---

### Sprint 6 — Week 12: Testing, Fixes & Demo
**Sprint Goal:** Make sure the whole app works together smoothly, rather than feeling like five separate pieces.

| Focus | Tasks | Owner |
|---|---|---|
| Cross-feature testing | Test the complete app using all 3 user types and all 10 features. | All (paired testing — test a teammate's feature, not your own) |
| Error handling | Apply `US-S05` throughout the app: show useful error messages, avoid losing entered information after an error, and do not show technical error details to users. | All, on own features |
| Missing-data handling | Apply `US-S04` to the map, timeline, correlation and comparison screens. | M1, M3, M4 |
| Data integrity | Do a final check that species, migration and sighting records are still correctly connected after creating, editing or removing data. | M4 |
| UI polish | Make the styling, navigation and empty messages consistent across the app. | All |
| Documentation | Finish the README, basic user guide and architecture notes. | Whole team, ~1 person coordinating |
| Demo prep | Prepare and practise a demo that shows all 3 user types. | All |
| Bug bash | Create a list of bugs found during testing and fix the most important ones first. | All |

**Definition of Done:** All 27 user stories, or the agreed simplified set, meet their acceptance criteria. The app works from start to finish for the final demo, and the team completes the final retrospective.

---

## 3. User Story Progress

| Sprint | New stories closed | Cumulative | % of 27 |
|---|---|---|---|
| 1 | S01, S02, S03 | 3 | 11% |
| 2–3 | E01, E04, E05, R01, R08, R09, R10, R11, A06, A07 | 13 | **48%** |
| 3 (checkpoint) | *(polish of above, no new closes)* | 13–14 | **~50% ✅** |
| 4–5 | E02, E03, E06–E09, R02–R07, R12, A01–A04, A08–A11 | 27 | 100% |
| 6 | *(S04, S05 applied across all — final testing and fixes, not new stories)* | 27 | 100% |

The plan aims to have about half of the user stories working by Week 9. Sprints 4–6 then focus on the more connected Researcher features and Admin moderation features.

---

## 4. Team Activities Every Sprint

- **Sprint Planning** (Monday): agree on the sprint goal, choose stories and break them into smaller tasks
- **Daily Standup** (~10 min): what I completed, what I am working on next, and any blockers
- **Sprint Review** (end of week): demonstrate the working software. Sprint 3 is also the 50% checkpoint demo.
- **Sprint Retrospective** (end of week): discuss what went well, what did not, and one change to make in the next sprint
- **Scrum Master role**: rotate each week so everyone gets a chance to lead the Scrum activities
 