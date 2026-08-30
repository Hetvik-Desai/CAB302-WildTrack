-- =====================================================================
-- WildTrack Database Schema
-- =====================================================================

PRAGMA foreign_keys = ON;

-- ---------------------------------------------------------------------
-- users
-- Needed for US-S01 (login), US-S02/S03 (roles/logout), US-A06/A07
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS users(
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL, -- bcrypt hash, never plaintext
    role TEXT NOT NULL CHECK (role IN ('EXPLORER', 'RESEARCHER', 'ADMIN')),
    is_active INTEGER NOT NULL DEFAULT 1, -- 1 = active, 0 = disabled account
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ---------------------------------------------------------------------
-- species
-- Needed for US-E04/E05 (profile + conservation), US-A02/A03/A04
-- is_active supports US-A04 "deactivate, don't destroy" requirement.
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS species(
    species_id INTEGER PRIMARY KEY AUTOINCREMENT,
    common_name TEXT NOT NULL,
    scientific_name TEXT,
    description TEXT, -- general profile
    fun_facts TEXT,
    conservation_status TEXT, -- e.g. IUCN category, nullable
    conservation_notes TEXT,
    is_active INTEGER NOT NULL DEFAULT 1, -- deactivated species is only hidden not deleted
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ---------------------------------------------------------------------
-- migration_records
-- Needed for US-E01 (map), US-R02 to R12 (filter/compare/correlate/history/alerts)
-- One row = one known location/point in a specie's migration route at a point in time.
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS migration_records(
    migration_id INTEGER PRIMARY KEY AUTOINCREMENT,
    species_id INTEGER NOT NULL,
    region TEXT, -- US-R03 region filter
    latitude REAL NOT NULL,
    longitude REAL NOT NULL,
    record_date TEXT NOT NULL, -- ISO date. Supports US-R04 time filter and US-R09 history
    sequence_order INTEGER,
    notes TEXT,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (species_id) REFERENCES species(species_id)
);

-- ---------------------------------------------------------------------
-- sightings
-- Needed for US-E06 to E09 (log/review/edit/status), US-A08 and A10 (moderation)
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS sightings(
    sighting_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NUll, -- who logged it
    species_id INTEGER NOT NULL,
    latitude REAL NOT NULL,
    longitude REAL NOT NULL,
    sighted_at TEXT NOT NULL, -- when the sighting occured
    description TEXT,
    status TEXT NOT NULL DEFAULT 'PENDING'
                                    CHECK (status IN ('PENDING', 'VERIFIED', 'FLAGGED', 'REJECTED')),
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (species_id) REFERENCES species(species_id)
);

-- ---------------------------------------------------------------------
-- environmental_data
-- Needed for US-R08 (correlation)
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS environmental_data(
    environmental_id INTEGER PRIMARY KEY AUTOINCREMENT,
    region TEXT,  -- matches migration records region for correlation
    variable_type TEXT NOT NULL, -- factors that can change example: temperature or rainfall
    value REAL,
    unit TEXT,
    recorded_date TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ---------------------------------------------------------------------
-- reports
-- Needed for US-A09 (moderating reported content)
-- ---------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS reports(
    report_id INTEGER PRIMARY KEY AUTOINCREMENT,
    sighting_id INTEGER NOT NULL, -- the content that is reported
    reported_by_user_id INTEGER, -- nullable
    reason TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'OPEN'
                                  CHECK (status IN('OPEN', 'RESOLVED')),
    resolution_outcome TEXT, -- eg: 'DISMISSED', 'SIGHTING REJECTED'
    resolution_notes TEXT,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    resolved_at TEXT,
    FOREIGN KEY (sighting_id) REFERENCES sightings(sighting_id),
    FOREIGN KEY (reported_by_user_id) REFERENCES users(user_id)
);

-- ---------------------------------------------------------------------
-- Indexes for the filters/joins the acceptance criteria call for
-- ---------------------------------------------------------------------

CREATE INDEX IF NOT EXISTS idx_migration_species ON migration_records(species_id);
CREATE INDEX IF NOT EXISTS idx_migration_region ON migration_records(region);
CREATE INDEX IF NOT EXISTS idx_migration_date ON migration_records(record_date);
CREATE INDEX IF NOT EXISTS idx_sightings_user ON sightings(user_id);
CREATE INDEX IF NOT EXISTS idx_sightings_species ON sightings(species_id);
CREATE INDEX IF NOT EXISTS idx_sightings_status ON sightings(status);
CREATE INDEX IF NOT EXISTS idx_environmental_region ON environmental_data(region);
CREATE INDEX IF NOT EXISTS idx_reports_status ON reports(status);
