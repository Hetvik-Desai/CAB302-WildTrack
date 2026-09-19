# WildTrack - Release Plan (Simple Version)

**CAB302 Agile Software Engineering - QUT**
**Team size:** 5 · **Total releases:** 3

---

## What is a Release Plan? (And how it's different from a Sprint Plan)

A **sprint plan** tells you *who does what, week by week*.

A **release plan** tells you *what the user actually gets to see or use, and when*. It's not important that, all sprint will end with something that is ready to release.
Sometimes, a sprint is mainly about working on the background stuff, fixing things, or building the foundation for future features.

For WildTrack, we're planning **3 releases** across our 6 sprints.

---

## Release 1 - Internal Build
**When:** End of Sprint 1 (Week 7)
**Who sees it:** Just the team (not for demo yet)

### Goal in one sentence:
The app opens, you can log in, and each type of user (Explorer, Researcher, Admin) lands on their own basic screen.

### What's included:
- Login screen that actually works and checks the database (`US-S01`).
- The app knows if you're an Explorer, Researcher, or Admin, and sends you to the right screen (`US-S02`, `US-S03`).
- A basic (mostly empty/placeholder) screen for each user type: explorer, researcher, admin.
- Database is set up and connected.

### Why we scoped it this way:
We deliberately left out *every* real feature here - no working map, no real species data, no admin tools. That's on purpose.
Login and role-routing are **blocking dependencies**: nobody can build a "Researcher-only" screen until roles exist, and nobody can show real data until the database connection exists.
Anything else in Sprint 1 would have been built on a foundation that might still change. So the scope is intentionally the *smallest possible thing that unblocks everyone else*.

### What changed to get here (Sprint 1):
- Database schema created (users, species, migration_records, sightings, environmental_data, reports) and SQLite connection wired up.
- Login screen built and connected to the database (`US-S01`).
- Role detection added so the app sends each user type to a different screen (`US-S02`, `US-S03`).
- Placeholder screens added for explorer dashboard, researcher dashboard, admin dashboard.
- Team agreed on folder structure, Git branching, and coding rules.

---

## Release 2 - MVP (Minimum Viable Product)
**When:** End of Sprint 3 (Week 9) - this is also our 50% checkpoint
**Who sees it:** Can be demoed to the tutor

### Goal in one sentence:
All three user types can log in and use **one core feature each**, fully working, with curated data and no crashes on empty data.

### What's included:
| Persona | Feature that works                                                                       |
|---|------------------------------------------------------------------------------------------|
| Explorer | Interactive map showing migration routes and species (`US-E01`)                          |
| Explorer | Species profile with basic info, fun facts, and conservation status (`US-E04`, `US-E05`) |
| Researcher | Environmental correlation tool (`US-R08`)                                                |
| Researcher | Migration timeline and migration pattern alerts (`US-R09`, `US-R10`, `US-R11`)           |
| Admin | User management and role permissions (`US-A06`, `US-A07`)                                |

### Why we scoped it this way:
We picked **exactly one feature per persona** instead of many half-finished ones. This matters because it means we always have *something complete to show*, rather than three personas each 60% done and nothing demoable.
We deliberately pushed search/filter, sighting logging, comparison tools, and species/content management to Release 3 - they're all real features, but they're **enhancements on top of the core feature** for their persona, not things a persona needs to be minimally useful.
For example: Explorers can already see the map and species info without search/filter; that filter just makes it faster to use, so it can be pushed back.

### What changed to get here (Sprints 2-3):
**After Sprint 2:**
- Map now shows real migration routes and species locations from SQLite, with route highlighting on selection (`US-E01`, first pass).
- Species profile shows real basic info and fun facts pulled from the `species` table (`US-E04`).
- Researcher screen lets a user pick a species/dataset and an environmental variable and see them together (`US-R08`, first pass).
- Basic migration timeline built, showing history in date order (part of `US-R09`).
- User management screen built: list users, view roles, Admin-only role assignment (`US-A06`, `US-A07`).
- *(Placeholder screens from Release 1 are now replaced with actual data.)*

**After Sprint 3 (this release):**
- Map now handles "no data" and "nothing selected" gracefully instead of breaking (`US-E01` fully done, `US-S04`).
- Species profile adds conservation status, with a clear message when that data is missing (`US-E05`, `US-S04`).
- Researcher correlation screen clearly shows when environmental data is missing, and visually separates migration data from environmental data (`US-R08` fully done).
- Pattern-change alerts added as a list, with the ability to open in accordance to the related migration data (`US-R10`, `US-R11`).
- Role permissions now update access immediately when a role changes, and the full access hierarchy is tested end-to-end (`US-A06`, `US-A07` fully done, `US-S02`).
- Whole team tested the full login to all-five-screens flow together.

---

## Release 3 - Final Release
**When:** End of Sprint 6 (Week 12)
**Who sees it:** Final demo, submitted for marking

### Goal in one sentence:
All 10 features are complete, connected to each other, and the whole app feels like one product instead of five separate parts stuck together.

### What's included (in addition to everything in Release 2):
| Persona | New feature that works |
|---|---|
| Explorer | Search & filter species, by name and region (`US-E02`, `US-E03`) |
| Explorer | Log, edit and track the status of your own sightings (`US-E06`-`US-E09`) |
| Researcher | Advanced filters and comparison views for species/regions/time (`US-R02`-`US-R07`, `US-R12`) |
| Admin | Create, edit and remove species records (`US-A02`, `US-A03`, `US-A04`, `US-A11`) |
| Admin | Full dashboard, plus a queue to review/flag/resolve sightings and reports (`US-A01`, `US-A08`-`US-A10`) |
| Whole app | Friendly error messages and "no data" messages everywhere (`US-S04`, `US-S05`) |

### Why we scoped it this way:
Everything left for Release 3 falls into two groups: **(1) features that depend on the MVP already existing** (you can't filter sightings before you can log them, you can't moderate reports before users can submit them)
and **(2) polish that only makes sense once the app is feature-complete** (consistent error handling and empty-states are hard to get right while features are still changing shape).
Doing them last helps to avoid redoing them once the underlying features changed. `US-S04`/`US-S05` were kept for Sprint 6
so they could be worked on together instead of being added bit by bit. This helped keep the app consistent, so all the screens use the same error style.


### What changed to get here (Sprints 4-6):
**After Sprint 4:**
- Species search (including partial names) and species/region filters added and wired into the map (`US-E02`, `US-E03`, first pass).
- Sighting-logging form built, with input validation (`US-E06`).
- Species/region/time filters added to the Researcher screen (`US-R02`, `US-R03`, `US-R04`).
- Admins can now create and edit species records (`US-A02`, `US-A03`).
- Basic Admin dashboard built, with navigation to species/user/content management (`US-A01`).

**After Sprint 5:**
- Filters can now be combined and cleared, with a "nothing matches" message (`US-E02`, `US-E03` fully done).
- Explorers can review/edit their own sightings and see accepted/flagged status (`US-E07`-`US-E09`).
- Researcher comparison views built for species, regions and time periods, including combined filters (`US-R05`-`US-R07`, `US-R12`).
- Admins can deactivate/remove species after confirmation, with related data kept correct (`US-A04`, `US-A11`).
- Admin review queue built for sightings/reports, with flag/reject/resolve actions (`US-A08`-`US-A10`).

**After Sprint 6 (this release):**
- Whole app tested end-to-end across all 3 user types and all 10 features, with paired testing (teammates testing each other's work, not their own).
- Consistent, non-technical error messages applied everywhere; entered data is no longer lost after an error (`US-S05`).
- "No data" handling applied consistently to map, timeline, correlation and comparison screens (`US-S04`).
- Data integrity double-checked (species/migration/sighting records stay correctly linked after edits/deletes).
- Styling, navigation and empty-state messages made consistent across every screen.
- README, user guide and architecture notes finished.
- Bug list compiled from testing, with the most important bugs fixed.
- Full demo prepared and practised.

### Why this counts as a release:
This is the version we actually hand in. Everything works together, the app doesn't break when data is missing,
and it can be demoed start-to-finish for all 3 user types without anyone needing to explain or say, "This is still in progress."

---

## Quick Summary Table

| Release | End of Sprint | What it proves |
|---|---|---|
| Release 1 | Sprint 1 | The app runs and logs people in correctly |
| Release 2 (MVP) | Sprint 3 | Each user type has one real, working feature |
| Release 3 (Final) | Sprint 6 | The full app works together, polished and demo-ready |

---

## A Simple Way to Explain This to Tutor or Team

> “We’re not just building 10 features and putting them together at the end. We’ve planned 3 main checkpoints.
> By Week 9, we should already have a basic working version of the app. By Week 12, we aim to have the full version ready.
> This way, even if we run into problems later, we’ll still have a working version to show from Week 9.”
