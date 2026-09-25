package com.wildtrack.dao;

import com.wildtrack.model.MigrationRecord;
import java.util.List;

/**
 * Defines the database operations needed for the migration timeline (US-R09).
 * Also reused by MapService (US-E01) and SpeciesManagementController (US-A05)
 * since both need the same migration record CRUD + species-option lookup.
 */
public interface MigrationRecordDAO {

    /** Returns every migration record for a species, sorted in date order. */
    List<MigrationRecord> findBySpeciesId(int speciesId);

    /** Returns all migration records for administrative maintenance. */
    List<MigrationRecord> findAll();

    /** Persists a new migration record; the DAO assigns its generated id. */
    void insert(MigrationRecord record);

    /** Saves changes to an existing migration record, matched by its migrationId. */
    void update(MigrationRecord record);

    /** Permanently removes a migration record by id — no soft-delete for these. */
    void delete(int migrationId);

    /** Returns every active species, for populating the timeline's species selector. */
    List<SpeciesOption> findActiveSpeciesOptions();

    /**
     * Minimal (id, name) pair used only to populate the species selector.
     * Deliberately not the full Species model - dropdowns only need id and
     * name, and this avoids pulling in inactive-species
     */
    class SpeciesOption {
        private final int speciesId;
        private final String commonName;

        public SpeciesOption(int speciesId, String commonName) {
            this.speciesId = speciesId;
            this.commonName = commonName;
        }

        public int getSpeciesId() {
            return speciesId;
        }

        public String getCommonName() {
            return commonName;
        }

        @Override
        public String toString() {
            // ComboBox uses toString() by default to render each item.
            return commonName;
        }
    }
}
