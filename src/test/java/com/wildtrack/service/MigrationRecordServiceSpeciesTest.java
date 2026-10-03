package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for US-A11: migration records must belong to an active species.
 * Species 1 is active, species 2 has been deactivated (so it is not in the active list).
 */
class MigrationRecordServiceSpeciesTest {

    private FakeMigrationDAO dao;
    private MigrationRecordService service;

    @BeforeEach
    void setUp() {
        dao = new FakeMigrationDAO();
        dao.activeSpecies.add(new MigrationRecordDAO.SpeciesOption(1, "Humpback whale"));
        service = new MigrationRecordService(dao);
    }

    private MigrationRecord makeRecord(int speciesId) {
        MigrationRecord record = new MigrationRecord();
        record.setMigrationId(10);
        record.setSpeciesId(speciesId);
        record.setRegion("Coral Sea");
        record.setLatitude(-20.5);
        record.setLongitude(150.0);
        record.setRecordDate("15-06-2023");
        return record;
    }

    @Test
    void createRecordIsSavedWhenSpeciesIsActive() {
        service.createRecord(makeRecord(1));

        assertEquals(1, dao.inserted.size());
    }

    @Test
    void updateRecordIsSavedWhenSpeciesIsActive() {
        service.updateRecord(makeRecord(1));

        assertEquals(1, dao.updated.size());
    }

    @Test
    void createRecordIsRejectedWhenSpeciesIsDeactivated() {
        assertThrows(IllegalArgumentException.class, () -> service.createRecord(makeRecord(2)));
        assertTrue(dao.inserted.isEmpty());
    }

    @Test
    void updateRecordIsRejectedWhenSpeciesIsDeactivated() {
        assertThrows(IllegalArgumentException.class, () -> service.updateRecord(makeRecord(2)));
        assertTrue(dao.updated.isEmpty());
    }

    // Fake DAO that keeps everything in lists so no database is needed
    private static class FakeMigrationDAO implements MigrationRecordDAO {
        final List<SpeciesOption> activeSpecies = new ArrayList<>();
        final List<MigrationRecord> inserted = new ArrayList<>();
        final List<MigrationRecord> updated = new ArrayList<>();

        @Override public List<MigrationRecord> findBySpeciesId(int speciesId) { return new ArrayList<>(); }
        @Override public List<MigrationRecord> findAll() { return new ArrayList<>(); }
        @Override public void insert(MigrationRecord record) { inserted.add(record); }
        @Override public void update(MigrationRecord record) { updated.add(record); }
        @Override public void delete(int migrationId) { }
        @Override public List<SpeciesOption> findActiveSpeciesOptions() { return activeSpecies; }
    }
}