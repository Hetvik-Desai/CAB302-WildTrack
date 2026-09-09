# WildTrack - Release Plan

**CAB302 Agile Software Engineering - QUT**
**Team size:** 5 · **Total releases:** 3 
---

## Release 1 - Internal Build
**When:** End of Sprint 1 (Week 7)

### Goal in one sentence:
The app opens, you can log in, and each type of user (Explorer, Researcher, Admin) lands on their own basic screen.

### What's included:
- Login screen that actually works and checks the database (`US-S01`)
- The app knows if you're an Explorer, Researcher, or Admin, and sends you to the right screen (`US-S02`, `US-S03`)
- A basic (mostly empty/placeholder) screen for each user type: map, researcher tools, species profile
- Database is set up and connected

---

## Release 2 - MVP (Minimum Viable Product)
**When:** End of Sprint 3 (Week 9)

### Goal in one sentence:
All three user types can log in and use **one core feature each**, fully working, with real data and no crashes on empty data.

### What's included:
| Persona | Feature that works |
|---|---|
| Explorer | Interactive map showing migration routes and species (`US-E01`) |
| Explorer | Species profile with basic info, fun facts, and conservation status (`US-E04`, `US-E05`) |
| Researcher | Environmental correlation tool (`US-R08`) |
| Researcher | Migration pattern alerts (`US-R09`, `US-R10`, `US-R11`) |
| Admin | User management and role permissions (`US-A06`, `US-A07`) |

**Access note:** Researcher accounts also have access to the Explorer features above (map, species profile) since Researcher is a superset of Explorer. Admin accounts have access to everything Explorers and Researchers can use, in addition to Admin tools.

---

## Release 3 - Final Release
**When:** End of Sprint 6 (Week 12)

### Goal in one sentence:
All 10 features are complete, connected to each other, and the whole app feels like one product instead of five separate parts stuck together.

### What's included

| Persona | New feature that works |
|---|---|
| Explorer | Search & filter species, by name and region (`US-E02`, `US-E03`) |
| Explorer | Log, edit and track the status of your own sightings (`US-E06`–`US-E09`) |
| Researcher | Advanced filters and comparison views for species/regions/time (`US-R02`–`US-R07`, `US-R12`) |
| Admin | Create, edit and remove species records (`US-A02`, `US-A03`, `US-A04`, `US-A11`) |
| Admin | Full dashboard, plus a queue to review/flag/resolve sightings and reports (`US-A01`, `US-A08`–`US-A10`) |
| Whole app | Friendly error messages and "no data" messages everywhere (`US-S04`, `US-S05`) |

**Access note:** the full role hierarchy is now in effect end to end — `Admin > Researcher > Explorer`. Explorers see only Explorer features; Researchers see Explorer features plus their own; Admins see everything.

## Quick Summary Table

| Release | End of Sprint | What it proves |
|---|---|---|
| Release 1 | Sprint 1 | The app runs and logs people in correctly |
| Release 2 (MVP) | Sprint 3 | Each user type has one real, working feature |
| Release 3 (Final) | Sprint 6 | The full app works together, polished and demo-ready |
 
---
