package com.wildtrack.dao;

import com.wildtrack.model.MigrationRecord;
import java.util.List;

/**
 * Defines the database operations needed for the migration timeline (US-R09).
 */
public interface MigrationRecordDAO {

    /** Returns every migration record for a species, sorted in date order. */
    List<MigrationRecord> findBySpeciesId(int speciesId);

    /** Returns all migration records for administrative maintenance. */
    List<MigrationRecord> findAll();

    void insert(MigrationRecord record);

    void update(MigrationRecord record);

    void delete(int migrationId);

    /** Returns every active species, for populating the timeline's species selector. */
    List<SpeciesOption> findActiveSpeciesOptions();

    /**
     * Minimal (id, name) pair used only to populate the species selector.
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
