package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Sighting;
import com.wildtrack.model.Species;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterisation tests, run against a real temporary SQLite database.
 * They describe behaviour that already exists: deactivating a species hides it from
 * active lists but keeps its migration and sighting rows.
 */
class SqliteSpeciesDAOTest {

    @TempDir
    Path tempDir;   // JUnit gives each test its own empty folder and deletes it afterwards

    private ConnectionProvider provider;
    private SqliteSpeciesDAO speciesDAO;
    private SqliteMigrationRecordDAO migrationDAO;
    private SqliteSightingDAO sightingDAO;

    // Create a fresh database and DAOs before each test.
    @BeforeEach
    void setUp() {
        provider = TestDatabase.create(tempDir);
        speciesDAO = new SqliteSpeciesDAO(provider);
        migrationDAO = new SqliteMigrationRecordDAO(provider);
        sightingDAO = new SqliteSightingDAO(provider);
    }

    // ----- helpers -----

    private int addSpecies(String commonName, String scientificName) {
        speciesDAO.insert(new Species(0, commonName, scientificName, null, null, null, null, true));
        return speciesDAO.findAllIncludingInactive().stream()
                .filter(s -> s.getCommonName().equals(commonName))
                .findFirst().orElseThrow().getSpeciesId();
    }

    private void addMigrationRecord(int speciesId) {
        MigrationRecord record = new MigrationRecord();
        record.setSpeciesId(speciesId);
        record.setRegion("Coral Sea");
        record.setLatitude(-20.5);
        record.setLongitude(150.0);
        record.setRecordDate("15-06-2023");
        migrationDAO.insert(record);
    }

    private void addSighting(int speciesId) {
        // sightings.user_id has a foreign key, so a user row has to exist first
        TestDatabase.execute(provider, "INSERT INTO users (username, email, password_hash, role) "
                + "VALUES ('tester', 'tester@test.com', 'not-a-real-hash', 'EXPLORER')");
        Sighting sighting = new Sighting();
        sighting.setUserId(1);
        sighting.setSpeciesId(speciesId);
        sighting.setLatitude(-20.5);
        sighting.setLongitude(150.0);
        sighting.setSightedAt("01-01-2024");
        sighting.setStatus("PENDING");
        sightingDAO.insert(sighting);
    }

    // ----- tests -----

    @Test
    void insertedSpeciesIsActiveAndFoundById() {
        int id = addSpecies("Humpback whale", "Megaptera novaeangliae");

        Species found = speciesDAO.findById(id).orElseThrow();

        assertEquals("Humpback whale", found.getCommonName());
        assertTrue(found.isActive());
    }

    @Test
    void deactivatedSpeciesIsHiddenFromFindByIdAndFindAll() {
        int id = addSpecies("Humpback whale", "Megaptera novaeangliae");

        speciesDAO.deactivate(id);

        assertTrue(speciesDAO.findById(id).isEmpty());
        assertTrue(speciesDAO.findAll().isEmpty());
    }

    @Test
    void deactivatedSpeciesIsStillReturnedByFindAllIncludingInactive() {
        int activeId = addSpecies("Humpback whale", "Megaptera novaeangliae");
        int inactiveId = addSpecies("Blue whale", "Balaenoptera musculus");

        speciesDAO.deactivate(inactiveId);

        assertEquals(1, speciesDAO.findAll().size());
        assertEquals(activeId, speciesDAO.findAll().get(0).getSpeciesId());
        assertEquals(2, speciesDAO.findAllIncludingInactive().size());
        assertFalse(speciesDAO.findAllIncludingInactive().stream()
                .filter(s -> s.getSpeciesId() == inactiveId)
                .findFirst().orElseThrow().isActive());
    }

    @Test
    void deactivatingSpeciesKeepsItsMigrationAndSightingRecords() {
        int id = addSpecies("Humpback whale", "Megaptera novaeangliae");
        addMigrationRecord(id);
        addSighting(id);

        speciesDAO.deactivate(id);

        assertEquals(1, migrationDAO.findBySpeciesId(id).size());
        assertEquals(1, sightingDAO.findAll().size());
    }

    @Test
    void deactivatingAnAlreadyInactiveSpeciesThrows() {
        int id = addSpecies("Humpback whale", "Megaptera novaeangliae");
        speciesDAO.deactivate(id);

        assertThrows(DataAccessException.class, () -> speciesDAO.deactivate(id));
    }

    @Test
    void deactivatingAnUnknownSpeciesThrows() {
        assertThrows(DataAccessException.class, () -> speciesDAO.deactivate(999));
    }
}