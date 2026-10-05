-- ============================================================================
-- WildTrack Seed / Mock Data
-- ============================================================================

-- ============================================================================

PRAGMA foreign_keys = ON;

-- ----------------------------------------------------------------------------
--  users
-- 1 admin, 1 researcher, 4 explorers (one inactive, one with zero sightings)
-- so role-based access (US-S02) and per-user ownership
-- (US-E07/E08) can actually be tested with more than one account.
-- Hash below is bcrypt("Password123!", cost 10 $2a$ prefix-jBCrypt compatible.)
-- ----------------------------------------------------------------------------

INSERT INTO users (user_id, username, email, password_hash, role, is_active) VALUES
(1,'admin_bob', 'admin@wildtrack.test','$2a$10$gAgkVPxfJxoguezu9lgta.qd3PHCr9pONgjN7GPBu0LMi2q.0D6CS','ADMIN',1),
(2,'dr_asha','asha@wildtrack.test','$2a$10$gAgkVPxfJxoguezu9lgta.qd3PHCr9pONgjN7GPBu0LMi2q.0D6CS','RESEARCHER',1),
(3,'explorer_jess','jess@wildtrack.test','$2a$10$gAgkVPxfJxoguezu9lgta.qd3PHCr9pONgjN7GPBu0LMi2q.0D6CS','EXPLORER',1),
(4,'explorer_marco','marco@wildtrack.test','$2a$10$gAgkVPxfJxoguezu9lgta.qd3PHCr9pONgjN7GPBu0LMi2q.0D6CS','EXPLORER',1),
(5,'explorer_priya','priya@wildtrack.test','$2a$10$gAgkVPxfJxoguezu9lgta.qd3PHCr9pONgjN7GPBu0LMi2q.0D6CS','EXPLORER',1), -- has 0 sightings: US-E07 empty state
(6,'explorer_casey','casey.explorer@wildtrack.test','$2a$10$gAgkVPxfJxoguezu9lgta.qd3PHCr9pONgjN7GPBu0LMi2q.0D6CS','EXPLORER',0); -- deactivated account, for account-status edge cases


-- ---------------------------------------------------------------------
-- species
-- 7 species covering: a normal fully-populated profile, a deactivated species (US-A04),
-- one missing conservation info (US-E05), one missing fun facts/description (US-E04)
-- and one with zero migration records at all (US-S04 empty-state on the map/timeline).

INSERT INTO species (species_id, common_name, scientific_name, description, fun_facts, conservation_status, conservation_notes, is_active) VALUES
(1,'Artic Tern','Sterna paradisaea',
 'A small seabird famous for having the longest migration of any known animal, travelling from Arctic breeding grounds to Antarctic waters and back each year.',
 'Arctic Terns see two summers a year and more daylight than any other creature on Earth.','Least Concern',
 'Population stable globally, though localised colonies are sensitive to disturbance.',1),

(2,'Monarch Butterfly','Danaus plexippus',
 'A migratory butterfly known for its multi-generational journey between Canada, the United States and central Mexico.',
 'No single butterfly completes the round trip - it takes three or four generations to finish the full migration cycle.',
 'Endangered','Eastern population has declined sharply due to habitat loss along the migration corridor.',1),

(3,'Humpback Whale','Megaptera novaeangliae',
 'A large baleen whale that migrates between cold, food-rich polar waters and warm tropical breeding grounds.',
 'Humpback whale songs can travel for many kilometres underwater and change from year to year.','Least Concern',
 'Recovered significantly since the commercial whaling ban, though ship-strike risk remains a concern.',1),

(4,'Grey Wolf','Canis lupus',
 'A wide-ranging predator whose packs follow seasonal prey movements between higher and lower elevations.',
 'Wolf packs can travel over 30 km in a single day while tracking migrating prey herds.',NULL, NULL,
 1), -- conservation info intentionally missing: US-E05 "clearly indicated when unavailable"

(5,'Snowy Owl','Bubo scandiacus',NULL,
 NULL, -- description/fun facts intentionally missing: US-E04 "do not display fabricated information"
'Vulnerable','Population fluctuates with lemming cycles in the Arctic tundra.',1),

(6,'Loggerhead Turtle','Caretta caretta',
 'A large marine turtle that hatches on tropical and subtropical beaches before undertaking long ocean migrations.',
 'Hatchlings can spend their first decade of life drifting across entire ocean basins before returning to coastal waters.',
 'Vulnerable','Nesting beaches are threatened by coastal development and light pollution.',
 1), -- has NO migration_records rows on purpose: US-S04 empty state

(7,'Passenger Pigeon','Ectopistes migratorius',
 'Once one of the most abundant birds in North America, forming migratory flocks so large they reportedly blocked out the sun.',
 'Flocks were historically estimated in the billions before the species was driven to extinction in the early 20th century.',
 'Extinct','Retained for historical/demo data only.',
 0); -- deactivated species: US-A04 (should not appear as an active species, but its data must remain consistent)


--  -------------------------------------------------------------------
-- migration records
-- one row = one point in specie's route at a point in time.
-- Two migration "years" are included for Arctic Tern, Monarch Butterfly and Humpback Whale
-- so that US-R07/US-R09 (historical / period comparison) has more than in period to compare.

-- The Monarch Butterfly 2024 leg into Mexico is deliberately 3 weeks
-- later than the 2023 leg - this is the "notable pattern change" the alert logic in US-R10/US-R11 should be able to detect.

-- Grey Wolf and Snowy Owl regions intentionally have NO matching rows
-- in environmental_data, to exercise the "environmental data unavailable" message in US-R08.

--  -------------------------------------------------------------------

INSERT INTO migration_records (species_id, region, latitude, longitude, record_date, sequence_order, notes) VALUES

-- Arctic Tern - 2023 leg
(1,'Arctic',78.2232,15.6267,'15-06-2023',1,'Breeding grounds, Svalbard'),
(1,'North Atlantic',40.0000,-30.0000,'20-08-2023',2,'Mid-migration staging area'),
(1,'South Atlantic',-20.0000,-10.0000,'05-10-2023',3,'Southbound transit'),
(1,'Antarctica',-66.2800,110.5300,'25-11-2023',4,'Wintering grounds'),

-- Arctic tern - 2024 leg (for year-over-year comparison)
(1,'Arctic',78.2232,15.6267,'18-06-2024',1,'Breeding grounds, Svalbard'),
(1,'North Atlantic',40.0000,-30.0000,'22-08-2024',2,'Mid-migration staging area'),
(1,'South Atlantic',-20.0000,-10.0000,'09-10-2024',3,'Southbound transit'),
(1,'Antarctic',-66.2800,110.5300,'27-11-2024',4,'Wintering grounds'),

-- Monarch Butterfly - 2023 leg (baseline timing)
(2,'Canada',45.4215,-75.6972,'01-08-2023',1,'Late-summer generation departs'),
(2,'Central USA',35.4676,-97.5164,'10-09-2023',2,'Refuelling stop'),
(2,'Mexico',19.6650,-100.2500,'05-11-2023',3,'Overwintering colony, Michoacan'),

-- Monarch Butterfly - 2024 leg (notably delayed arrival - pattern change)
(2,'Canada',45.4215,-75.6972,'03-08-2024',1,'Late-summer generation departs'),
(2,'Central USA',35.4676,-97.5164,'14-09-2024',2,'Refuelling stop'),
(2,'Mexico',19.6650,-100.2500,'27-11-2024',3,'Overwintering colony arrival 3 weeks later than 2023'),

-- Humpback Whale 2023 - leg
(3,'Antarctica',-64.8000,-60.0000,'10-02-2023',1,'Summer feeding grounds'),
(3,'Pacific Coast',20.0000,-105.0000,'05-15-2023',2,'Migratory Corridor'),
(3,'Hawaii',21.3069,-157.8583,'01-07-2023',3,'Breeding grounds'),

-- Humpback Whale - 2024 leg
(3,'Antarctica',-64.8000,-60.0000,'12-02-2024',1,'Summer feeding grounds'),
(3,'Pacific Coast',20.0000,-105.0000,'18-05-2024',2,'Migratory corridor'),
(3,'Hawaii',21.3069,-157.8583,'03-07-2024',3,'Breeding grounds'),

-- Grey Wolf - single short-range seasonal movement, region has no environmental_data rows
(4,'Rocky Mountains',44.4280,-110.5885,'01-05-2024',1,'High-elevation summer range'),
(4,'Yellowstone',44.9800,-110.6862,'10-11-2024',2,'Lower-elevation winter range'),

-- Snowy Owl - sparse data, region has no environmental_data rows
(5,'Arctic Tundra',70.2000,-148.0000,'01-06-2024',1,'Nesting site'),
(5,'Northern Plains',46.8083,-100.7837,'01-12-2024',2,'Winter irruption range');

-- (species_id 6, Loggerhead Turtle: no rows here on purpose - US-S04)

-- Historical/extinct reference data for the deactivated Passenger Pigeon,
-- so US-A11 "existing associated data stays correctly linked" can be
-- checked even though species itself is inactive.
INSERT INTO migration_records (species_id, region, latitude, longitude, record_date, sequence_order, notes) VALUES
(7,'Great Lakes',44.0000,-83.0000,'01-04-1870',1,'Historical nesting record (archival/demo only)');


--  -------------------------------------------------------------------
-- environmental data
-- covers most (not all) of the regions used above so US-R08 correlation
-- has real data to show, while Rocky Mountains/Yellowstone and the
-- Snowy Owl regions stay empty on purpose.(note given above)
--  -------------------------------------------------------------------

INSERT INTO environmental_data (region, variable_type, value, unit, recorded_date) VALUES
('Arctic','temperature',4.2,'celsius','15-06-2023'),
('Arctic','temperature',5.0,'celsius','18-06-2024'),
('North Atlantic','temperature',14.8,'celsius','20-08-2023'),
('North Atlantic','temperature',15.1,'celsius','22-08-2024'),
('South Atlantic','rainfall',22.0,'mm','05-10-2023'),
('South Atlantic','rainfall',19.5,'mm','09-10-2024'),
('Antarctic','temperature',-8.5,'celsius','25-11-2023'),
('Antarctic','temperature',-7.9,'celsius','27-11-2024'),
('Canada','temperature',18.3,'celsius','01-08-2023'),
('Canada','temperature',18.9,'celsius','03-08-2024'),
('Central USA','rainfall',35.0,'mm','10-09-2023'),
('Central USA','rainfall',28.4,'mm','14-09-2024'),
('Mexico','temperature',21.7,'celsius','05-11-2023'),
('Mexico','temperature',22.4,'celsius','27-11-2024'),
('Pacific Coast','temperature',19.0,'celsius','15-05-2023'),
('Hawaii','temperature',26.5,'celsius','01-07-2023');

--  -------------------------------------------------------------------
-- sightings
-- Multiple explorers, all four status values represented, so US-E07
-- (review), US-E08 (edit own only), US-E09 (status feedback) and
-- US-A08/A10 (admin moderation) all have something to work with.
-- explorer_priya (user_id 5) has zero sightings on purpose (empty state).
--  -------------------------------------------------------------------

INSERT INTO sightings (sighting_id, user_id, species_id, latitude, longitude, sighted_at, description, status) VALUES
(1,3,1,78.10,15.50,'20-06-2024','Small flock of Arctic Terns near the breeding cliffs.','VERIFIED'),
(2,3,2,35.40,-97.40,'09-12-2024','Large cluster of Monarchs resting on a roadside tree.','PENDING'),
(3,3,4,44.40,-110.55,'03-05-2024','Wolf pack of six spotted moving uphill at dawn.','VERIFIED'),
(4,4,3,21.30,-157.85,'05-07-2024','Humpback breaching repeatedly close to shore.','VERIFIED'),
(5,4,5,46.80,-100.78,'03-12-2024','Possible Snowy Owl sighting, distant and partially obscured.','FLAGGED'),
(6,4,2,19.70,-100.20,'30-11-2024','Photo submitted of what looks like a moth, not a Monarch.','REJECTED'),
(7,6,1,78.30,15.70,'25-06-2024','Old account, sighting logged before it was deactivated.','PENDING'),

-- Sprint 5 moderation demo: five extra items for a fuller Admin queue.
(8,3,1,77.95,16.10,'14-06-2025','Arctic Terns observed circling above a coastal survey station.','PENDING'),
(9,4,2,34.95,-98.10,'18-09-2025','Monarch cluster reported beside a highway rest area.','PENDING'),
(10,3,3,20.85,-156.75,'22-07-2025','Single Humpback whale seen travelling north offshore.','PENDING'),
(11,4,4,45.10,-110.80,'02-10-2025','Grey Wolf tracks and a brief visual observation near a trail.','PENDING'),
(12,3,5,47.20,-101.30,'12-12-2025','Snowy Owl observed on a fence line at dusk.','PENDING');

-- ---------------------------------------------------------------------
-- reports
-- Linked to the FLAGGED/REJECTED sightings above, mixing OPEN and
-- RESOLVED status, and one system/anonymous report with no reporter,
-- to cover US-A09's full moderation-outcome lifecycle.
-- ---------------------------------------------------------------------

INSERT INTO reports (sighting_id, reported_by_user_id, reason, status, resolution_outcome, resolution_notes, resolved_at) VALUES
(6,3,'Photo does not appear to show a Monarch Butterfly.','RESOLVED','SIGHTING REJECTED',
 'Confirmed as a moth after review; sighting rejected.','2024-12-01 09:15:00'),
(5,NULL,'Distance and image quality make species identification unreliable.','OPEN',NULL,
 NULL,NULL),
(2,4,'Location seems inconsistent with known Monarch corridor for this date.','OPEN',NULL,
 NULL,NULL),

-- One open report per Sprint 5 demo sighting. These make it possible to
-- demonstrate both dismissing a report and rejecting the reported content.
(8,4,'Coordinates should be checked against the coastal survey log.','OPEN',NULL,
 NULL,NULL),
(9,3,'The report may be a different butterfly species.','OPEN',NULL,
 NULL,NULL),
(10,NULL,'The observation needs confirmation before being verified.','OPEN',NULL,
 NULL,NULL),
(11,3,'Reported location may be outside the usual pack range.','OPEN',NULL,
 NULL,NULL),
(12,4,'Photo quality is too low to confirm the species.','OPEN',NULL,
 NULL,NULL);








