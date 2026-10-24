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
Estimates are story points representing relative effort. Status reflects real progress as of now (end of Sprint 6).

### Cross-cutting (Auth, RBAC, error/data handling)

| ID | Story (short)                                                                             | Priority | Est. | Sprint | Owner             | Status |
|---|-------------------------------------------------------------------------------------------|---|---|---|-------------------|---|
| US-S01 | Login authenticates against DB                                                            | Must | 3 | 1 | M5                |  Done |
| US-S02 | Route user to correct role dashboard                                                      | Must | 3 | 1 | M5                |  Done |
| US-S03 | Session and Role handling                                                           | Must | 2 | 1 | M5                |  Done |
| US-S04 | Handle missing/empty data gracefully                                                      | Should | 3 | 3 & 6 | All (own feature) |  Done |
| US-S05 | Handle app errors without technical detail leaking to user                                | Should | 3 | 6 | All (own feature) |  Done |
| US-S06 | Role-based dashboard navigation (click "WildTrack" in navbar to return to role dashboard) | Should | 3 | 5 | M2                | Done - added after user testing |

### Explorer

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-E01 | Interactive migration map with route highlighting | Must | 8 | 2-3 | M1 |  Done |
| US-E02 | Search species (partial name match) | Should | 5 | 4-5 | M1 |  Done |
| US-E03 | Filter map by region | Should | 5 | 4-5 | M1 |  Done |
| US-E04 | Species profile with fun facts | Must | 5 | 2 | M2 |  Done |
| US-E05 | Conservation status on profile | Must | 3 | 3 | M2 |  Done |
| US-E06 | Log a sighting (with validation) | Should | 5 | 4 | M2 |  Done |
| US-E07 | Review own sightings | Should | 3 | 5 | M2 |  Done |
| US-E08 | Edit own sightings | Should | 3 | 5 | M2 |  Done |
| US-E09 | Sighting accepted/flagged status feedback | Could | 2 | 5 | M2 |  Done |

### Researcher

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-R01 | Researcher-only screen access gating | Must | 2 | 1 | M3 |  Done |
| US-R02 | Filter by species | Should | 3 | 4 | M3 |  Done |
| US-R03 | Filter by region | Should | 3 | 4 | M3 |  Done |
| US-R04 | Filter by time period | Should | 3 | 4 | M3 |  Done |
| US-R05 | Compare across species | Should | 5 | 5 | M3 |  Done |
| US-R06 | Compare across regions | Should | 5 | 5 | M3 |  Done |
| US-R07 | Compare across time periods | Could | 5 | 5 | M3 |  Done |
| US-R08 | Environmental correlation tool | Must | 8 | 2-3 | M3 |  Done |
| US-R09 | Migration timeline/history view | Must | 5 | 2 | M4 |  Done |
| US-R10 | Detect notable migration pattern changes | Must | 5 | 3 | M4 |  Done |
| US-R11 | Alert list linked back to underlying data | Must | 3 | 3 | M4 |  Done |
| US-R12 | Combined filters across comparison views | Could | 5 | 5 | M3 |  Done |

### Admin

| ID | Story (short) | Priority | Est. | Sprint | Owner | Status |
|---|---|---|---|---|---|---|
| US-A01 | Admin dashboard shell + navigation | Should | 3 | 4 | M5 |  Done |
| US-A02 | Create species record | Should | 3 | 4 | M4 |  Done |
| US-A03 | Edit species record | Should | 3 | 4 | M4 |  Done |
| US-A04 | Deactivate/remove species (with confirmation) | Should | 3 | 5 | M4 |  Done |
| US-A05 | Manage migration data so it stays accurate/up to date | Should | 5 | 4 | M4 | Done |
| US-A06 | List users + assigned roles | Must | 5 | 2 | M5 |  Done |
| US-A07 | Admin-gated role assignment | Must | 3 | 3 | M5 |  Done |
| US-A08 | Review sighting/report queue | Should | 5 | 5 | M5 |  Done |
| US-A09 | Moderate Reported content | Should | 3 | 5 | M5 |  Done |
| US-A10 | Flag/Reject sightings | Could | 3 | 5 | M5 |  Done |
| US-A11 | Data integrity across species/migration/sighting links | Should | 3 | 5 & 6 | M4 |  Done |

---


## 2. Sprint-by-Sprint Plan

### Sprint 1 - Week 7: Project Setup - COMPLETE
**Sprint Goal:** Get the basic JavaFX app running with login, different screens for each user type, and a working SQLite database. This will be the base for the rest of the app.

| Member | Planned                                                                         | Actual outcome |
|---|---------------------------------------------------------------------------------|--------------|
| M5 (led) | DB schema, SQLite connection, login, role routing | Done         |
| M1 | WebView + Leaflet map loads with dummy markers                                  | Done         |
| M2 | Empty species-profile screen + nav stub                                         | Done         |
| M3 | Empty Researcher screen, role-gated                                             | Done         |
| M4 | Mock migration dataset drafted (GeoJSON/CSV)                                    | Done         |
| All | Folder structure, Git branching, coding conventions agreed                      | Done         |

**Sprint outcome:** All Sprint 1 stories closed. App boots, logs in, routes by role.

**Retrospective:**
- *What went well:* Schema-first approach worked - downstream data was written to conform to the schema rather than the schema being reverse-engineered from the data, which avoided rework.
- *What was tricky:* Establishing a clean layered contract early (Controller - Service - DAO - Model) took longer than expected.
- *Action carried into Sprint 2:* Confirm branch-naming convention as a team before more people are branching simultaneously.

---

### Sprint 2 - Week 8: Main Features - Part 1 - COMPLETE
**Sprint Goal:** Get the first working version of each main feature.

| Member | Planned                                                           | Actual outcome |
|---|-------------------------------------------------------------------|---------------|
| M1 | Map markers from SQLite, route highlighting                       | Done          |
| M2 | Species profile pulling from table                                | Done          |
| M3 | Environmental correlation view (`US-R08`, first pass)             | Done          |
| M4 | Migration timeline view (`US-R09`, first pass)                    | Done          |
| M5 | User management screen - list users, Admin-gated role assignment  | Done          |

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
- 13 Must-have stories closed (`US-S01`-`US-S03`, `US-R01`, `US-E01`, `US-E04`, `US-E05`, `US-R08`, `US-R09`, `US-R10`, `US-R11`, `US-A06`, `US-A07`)
- App is demoable start-to-finish for all three roles

**Retrospective:**
- *What went well:* Because primaries were chosen as each persona's "anchor" feature back in Sprint 1 planning, the Sprint 3 demo genuinely showed a coherent app rather than five disconnected screens.
- *What was tricky:* Researcher-side stories (`US-R08`-`US-R11`) needed the most cross-checking, since correlation and timeline both read from `migration_records` and `environmental_data` - worth watching for the same overlap risk with `US-R02`-`US-R07` in Sprint 4-5.

---

### Sprint 4 - Week 10: Remaining Features - Part 1 - COMPLETE
**Sprint Goal:** Start the second set of features, then put the app in front of real users at the end of the sprint to find out what is confusing before the final features are built.

| Member | Planned | Actual outcome                                                                                                                                                                                      |
|---|---|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| M1 | Build species search, including partial names, and species/region filters. Connect these filters to the map. (`US-E02`, `US-E03`) | Done. Partial-name species search and species/region filters work and are wired into the map. Combining filters, clearing them and the "nothing matches" message were left for Sprint 5 as planned. |
| M2 | Build the form for logging an animal sighting and check that the entered information is valid. (`US-E06`) | Done. Required fields are validated, incomplete or invalid sightings cannot be submitted, and each saved sighting is tied to the logged-in User's account with a confirmation message.              |
| M3 | Add species, region and time filters to the Researcher screen. (`US-R02`, `US-R03`, `US-R04`) | Done. All three filters work on the Researcher screen, and invalid time ranges are rejected with a clear message.                                                                                   |
| M4 | Allow Admins to create and edit species records. (`US-A02`, `US-A03`, `US-A05`) | Done. Species create/edit and migration-data management work with validation. `SpeciesDAO` method signatures were agreed with M2 before work started, as flagged earlier.                           |
| M5 | Build the basic Admin dashboard and add navigation to species, user and content management. (`US-A01`) | Done. Dashboard shell links to species, user and content management and is blocked for non-Admin users.                                                                                             |
| All | User testing session at the end of the sprint: 3 users complete a set of tasks on the app while the team observes and records feedback | Done. Feedback was logged and triaged into the Sprint 5 backlog (see Sprint 5 review).                                                                                                              |

**Definition of Done:** The main use case for each new feature works, and invalid input is rejected with clear feedback.

**Sprint outcome - review:**
- `US-E06`, `US-R02`-`US-R04`, `US-A01`, `US-A02`, `US-A03` and `US-A05` closed. `US-E02` and `US-E03` first pass delivered (complete in Sprint 5).
- Definition of Done met: each new feature's main use case works and invalid input (sighting form, time ranges, species forms) is rejected with clear feedback.
- App demoed end-to-end for all three roles, then handed to 3 users for the first external usability test. Their feedback fed directly into Sprint 5 planning.

**Retrospective:**
- *What went well:* Every member had a self-contained feature on their own controller/service/DAO files, so five features landed in one week with very few merge conflicts. Agreeing `SpeciesDAO` signatures between M2 and M4 up front prevented the overlap risk noted in the project structure.
- *What was tricky:* Writing validation separately for each form (sightings, species, time ranges) produced slightly different error wording and behaviour. Watching real users for the first time also showed that things the team found obvious were not obvious to someone new to the app.
- *Action carried into Sprint 5:* Triage the 3-user feedback and add the resulting work to the Sprint 5 plan. Align validation and error wording across forms.

---

### Sprint 5 - Week 11: Finish Remaining Features - COMPLETE
**Sprint Goal:** Finish the remaining features and spend extra time on the Researcher comparison tools, which are one of the more difficult parts of the app. Also act on the feedback from the 3-user test run at the end of Sprint 4.

| Member        | Planned | Actual outcome                                                                                                                                                                                                                                                      |
|---------------|---|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| M1            | Allow users to combine species and region filters, clear the filters, and see a message when nothing matches. (`US-E02`, `US-E03` AC completion) | Done. Species and region filters combine correctly, can be cleared back to the full dataset, and show a clear message when nothing matches. Also updated the Migration Map's existing dashboard control to follow the new role-based navigation (`US-S06` AC-07).   |
| M2            | Allow Explorers to review and edit their own sightings and see whether a sighting was accepted or flagged. (`US-E07`, `US-E08`, `US-E09`) | Done. Explorers see only their own sightings (with an empty-state message), can edit them with re-validation, and see a status that never shows an unreviewed sighting as verified.                                                                                 |
| M3            | Build comparison views for species, regions and time periods, including combined filters. (`US-R05`, `US-R06`, `US-R07`, `US-R12`) | Done. Species, region and time-period comparisons work with combined filters, clear labelling, and an "insufficient data" message where needed.                                                                                                                     |
| M4            | Allow Admins to deactivate or remove species after confirmation and check that related data stays correct. (`US-A04`, `US-A11`) | Done. Deactivation requires confirmation and is Admin-only, deactivated species no longer appear as active and related migration and sighting records stay consistent. Final integrity check continues in Sprint 6.                                                 |
| M5            | Build a queue for Admins to review sightings and reports. Admins can flag, reject or resolve them. (`US-A08`, `US-A09`, `US-A10`) | Done. Review queue shows each sighting and report with its submitter, supports flag/reject/resolve, and a report cannot be both resolved and unresolved.                                                                                                            |
| M2(led) + All | Act on user-testing feedback: add and implement `US-S06` (role-based dashboard navigation) and remove redundant "Back to Dashboard" buttons | Done. Clicking the "Wildtrack" name in the navbar now opens the dashboard for the user's role (Explorer or Researcher) from any page, with role-based access control preserved. Redundant "Back to Dashboard" buttons were removed from pages that have the navbar. |

**Definition of Done:** All planned features for this stage meet their acceptance criteria. Actions that delete or deactivate data require confirmation and are only available to authorized users.

**Sprint outcome - review (user feedback):**
- All planned Sprint 5 stories closed (`US-E02`, `US-E03`, `US-E07`-`US-E09`, `US-R05`-`US-R07`, `US-R12`, `US-A04`, `US-A08`-`US-A10`, and the Sprint 5 part of `US-A11`) plus the new `US-S06`. No story was moved to a fallback.
- **This sprint was driven by user feedback.** At the end of Sprint 4, three users who had not built the app tried it while the team observed. Their feedback was reviewed at Sprint 5 planning, and it is the reason a new story was added mid-project.
- **What the users told us:** moving around the app was the main friction point. Users had no consistent way back to their dashboard. Some pages had a separate "Back to Dashboard" button, others had none, and the Migration Map was different again. Users expected the "Wildtrack" name in the navigation bar to take them home.
- **What we changed:** the feedback was written up as `US-S06` with 10 acceptance criteria. The "Wildtrack" navbar name now links to the correct dashboard for the user's role, from any page. Redundant "Back to Dashboard" buttons were removed, and the Migration Map keeps its own control, which now uses the same role-aware routing.
- **Safety check:** because the change touches routing and permissions, it was tested for all three roles. Explorers still cannot reach Researcher-only features, an invalid or missing role follows the normal authentication process, and existing routes still work (`US-S06` AC-04, AC-08, AC-10).
- **Why it matters:** `US-S06` is one of the first story that came from users instead of from the team's own backlog. This shows the plan was adjusted based on evidence, which is the point of an agile process.
- Definition of Done met: all features meet their acceptance criteria, and delete/deactivate actions require confirmation and are limited to authorised users.

**Retrospective:**
- *What went well:* Testing with outsiders before the final features were built meant the navigation problem was fixed in one sprint rather than discovered at the demo. Because `US-S06` was one focused change with clear acceptance criteria, it was added without putting any other Sprint 5 story at risk. The comparison tools, the hardest part of the app, were finished with time left over.
- *What was tricky:* Adding a story mid-sprint meant re-checking every screen that had its own dashboard button, and the Migration Map did not follow the same navbar pattern as other pages. Several teammates had to touch navigation code that belonged to someone else, so changes were announced in chat first.
- *Action carried into Sprint 6:* Include navigation and role-routing in the paired cross-feature tests, and do the final consistency pass on error and empty-state messages (`US-S04`, `US-S05`).

### Sprint 6 - Week 12: Testing, Fixes & Demo - COMPLETE
**Sprint Goal:** Make sure the whole app works together smoothly, rather than feeling like five separate pieces.

| Focus | Tasks | Owner | Actual outcome                                                                                                                                                                                                       |
|---|---|---|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Cross-feature testing | Test the complete app using all 3 user types and all 10 features. | All (paired testing - test a teammate's feature, not your own) | Done. Every feature was tested by a teammate who did not build it, using the seeded Explorer, Researcher and Admin accounts, including the empty-state, deactivated-account and flagged/rejected-sighting test data. |
| Error handling | Apply `US-S05` throughout the app: show useful error messages, avoid losing entered information after an error, and do not show technical error details to users. | All, on own features | Done. Each owner reviewed their own features, user-facing messages are plain language and technical details are no longer shown.                                                                                     |
| Missing-data handling | Apply `US-S04` to the map, timeline, correlation and comparison screens. | M1, M3, M4 | Done. Map, timeline, correlation and comparison screens show a clear message for missing data and never treat it as zero activity.                                                                                   |
| Data integrity | Do a final check that species, migration and sighting records are still correctly connected after creating, editing or removing data. | M4 | Done. Final check passed after creating, editing and deactivating species (`US-A11` closed).                                                                                                                         |
| UI polish | Make the styling, navigation and empty messages consistent across the app. | All | Done. Styling, navigation (including the `US-S06` navbar link) and empty-state wording are consistent across screens.                                                                                                |
| Documentation | Finish the README, basic user guide and architecture notes. | 1 person coordinating | Done. README (feature status table and story-to-code-to-test links), user guide and architecture notes completed.                                                                                                    |
| Demo prep | Prepare and practise a demo that shows all 3 user types. | All | Done. Demo rehearsed end-to-end for all three roles.                                                                                                                                                                 |
| Bug bash | Create a list of bugs found during testing and fix the most important ones first. | All | Done. Bug list compiled from paired testing, the most important bugs were fixed first.                                                                                                                               |

**Definition of Done:** All 38 user stories meet their acceptance criteria. The app works from start to finish for the final demo, and the team completes the final retrospective.

**Sprint outcome - review:**
- All 38 user stories (`US-S01`to`US-S06`, `US-E01`to`US-E09`, `US-R01`to`US-R12`, `US-A01`to`US-A11`) are closed, so the full set was delivered with no simplified set needed.
- `US-S04` and `US-S05` were applied across the whole app, and `US-A11` was checked after the final data changes.
- The app runs from login to every feature for all three user types.

**Retrospective (final):**
- *What went well:* Building each persona's anchor feature first (Sprints 1-3) gave a working app at the 50% checkpoint, and the remaining features were added on top without rewriting it. The layered Controller - Service - DAO - Model structure let five people work in parallel. Paired testing found bugs that the feature owners had missed. Real user feedback improved the app, as `US-S06` shows.
- *What was tricky:* Keeping error and empty-state handling consistent across five owners needed a dedicated final sweep. Interface and shared-model changes (for example `updateRole()` in Sprint 2) affected more files than expected, and Sprint 4-5 documentation such as the README status table had to be kept up to date alongside the code.
- *What we would do differently:* Run user testing earlier and more than once (we did it once, at the end of Sprint 4). Agree a shared validation and error-message approach in Sprint 4 instead of Sprint 6.

