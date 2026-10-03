package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Species;
import org.junit.jupiter.api.Test;
import com.wildtrack.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sprint 4 M4 tests for US-A02, US-A03, and US-A05.
 * DAO fakes make these tests and prevent test data being written to SQLite.
 * Services under test are constructed via their DAO-accepting constructors (constructor injection),
 */
class AdminDataManagementServiceTest {

    @Test
    void createSpecies_withRequiredFields_normalisesAndSavesActiveRecord() {
        FakeSpeciesDAO dao = new FakeSpeciesDAO();
        SpeciesService service = new SpeciesService(dao);
        Species species = species("  Green Turtle  ", "  Chelonia mydas  ");
        species.setDescription("  Marine turtle  ");

        service.createSpecies(species);

        assertEquals(1, dao.inserted.size());
        assertTrue(species.isActive());
        assertEquals("Green Turtle", species.getCommonName());
        assertEquals("Chelonia mydas", species.getScientificName());
        assertEquals("Marine turtle", species.getDescription());
    }

    @Test
    void createSpecies_withoutRequiredName_rejectsRecord() {
        SpeciesService service = new SpeciesService(new FakeSpeciesDAO());
        Species species = species("", "Chelonia mydas");

        assertThrows(IllegalArgumentException.class, () -> service.createSpecies(species));
    }

    @Test
    void createSpecies_withDuplicateScientificName_rejectsRecord() {
        FakeSpeciesDAO dao = new FakeSpeciesDAO();
        dao.active.add(speciesWithId(4, "Green Turtle", "Chelonia mydas"));
        SpeciesService service = new SpeciesService(dao);

        assertThrows(IllegalArgumentException.class,
                () -> service.createSpecies(species("Turtle", "chelonia MYDAS")));
        assertTrue(dao.inserted.isEmpty());
    }

    @Test
    void updateSpecies_withSelectedRecord_savesChanges() {
        FakeSpeciesDAO dao = new FakeSpeciesDAO();
        SpeciesService service = new SpeciesService(dao);
        Species species = speciesWithId(7, "Old name", "Old scientific name");
        species.setCommonName("Updated name");

        service.updateSpecies(species);

        assertSame(species, dao.updated);
        assertEquals("Updated name", dao.updated.getCommonName());
    }

    @Test
    void deactivateSpecies_delegatesWithoutDeletingAssociatedData() {
        FakeSpeciesDAO dao = new FakeSpeciesDAO();
        SpeciesService service = new SpeciesService(dao);

        User admin = new User();
        admin.setRole(User.Role.ADMIN);
        admin.setActive(true);

        service.deactivateSpecies(admin, 12);

        assertEquals(12, dao.deactivatedId);
    }

    // End-to-end check: a newly created active species with one migration
    // record should be visible through all three read paths - species profile,
    // the map, and the timeline - since they all read from the same underlying DAO data.
    @Test
    void activeNewSpeciesWithMigrationRecord_isAvailableToProfileMapAndTimeline() {
        FakeSpeciesDAO speciesDAO = new FakeSpeciesDAO();
        FakeMigrationRecordDAO migrationDAO = new FakeMigrationRecordDAO(speciesDAO);
        SpeciesService speciesService = new SpeciesService(speciesDAO);
        MigrationRecordService migrationService = new MigrationRecordService(migrationDAO);
        MapService mapService = new MapService(migrationDAO);
        Species newSpecies = species("Red Knot", "Calidris canutus");

        speciesService.createSpecies(newSpecies);
        MigrationRecord record = migrationRecord(newSpecies.getSpeciesId(), -27.4698, 153.0251, "15-06-2024");
        migrationService.createRecord(record);

        // Species profile obtains the active record through SpeciesService.
        assertEquals("Red Knot", speciesService.getSpeciesProfile(newSpecies.getSpeciesId()).orElseThrow().getCommonName());
        // MapService receives the active species and its linked route points.
        assertEquals(newSpecies.getSpeciesId(), mapService.getSpecies().get(0).getSpeciesId());
        assertEquals(1, mapService.getAllRecords().size());
        assertEquals(record, mapService.getRouteForSpecies(newSpecies.getSpeciesId()).get(0));
        // TimelineController uses this same DAO method for its selected species.
        assertEquals(record, migrationDAO.findBySpeciesId(newSpecies.getSpeciesId()).get(0));
    }

    @Test
    void createMigrationRecord_withValidData_normalisesAndSaves() {
        FakeMigrationRecordDAO dao = new FakeMigrationRecordDAO();
        MigrationRecordService service = new MigrationRecordService(dao);
        MigrationRecord record = migrationRecord(3, -27.4698, 153.0251, " 15-06-2024 ");
        record.setRegion("  Queensland ");

        service.createRecord(record);

        assertSame(record, dao.inserted);
        assertEquals("15-06-2024", record.getRecordDate());
        assertEquals("Queensland", record.getRegion());
    }

    @Test
    void createMigrationRecord_withInvalidCoordinates_rejectsRecord() {
        MigrationRecordService service = new MigrationRecordService(new FakeMigrationRecordDAO());
        MigrationRecord record = migrationRecord(3, 91.0, 153.0251, "15-06-2024");

        assertThrows(IllegalArgumentException.class, () -> service.createRecord(record));
    }

    @Test
    void createMigrationRecord_withInvalidDate_rejectsRecord() {
        MigrationRecordService service = new MigrationRecordService(new FakeMigrationRecordDAO());
        MigrationRecord record = migrationRecord(3, -27.4698, 153.0251, "2024/06/15");

        assertThrows(IllegalArgumentException.class, () -> service.createRecord(record));
    }

    @Test
    void updateAndDeleteMigrationRecord_delegateForSelectedRecord() {
        FakeMigrationRecordDAO dao = new FakeMigrationRecordDAO();
        MigrationRecordService service = new MigrationRecordService(dao);
        MigrationRecord record = migrationRecord(3, -27.4698, 153.0251, "15-06-2024");
        record.setMigrationId(21);

        service.updateRecord(record);
        service.deleteRecord(21);

        assertSame(record, dao.updated);
        assertEquals(21, dao.deletedId);
    }

    private static Species species(String commonName, String scientificName) {
        Species species = new Species();
        species.setCommonName(commonName);
        species.setScientificName(scientificName);
        return species;
    }

    private static Species speciesWithId(int id, String commonName, String scientificName) {
        Species species = species(commonName, scientificName);
        species.setSpeciesId(id);
        species.setActive(true);
        return species;
    }

    private static MigrationRecord migrationRecord(int speciesId, double latitude, double longitude, String date) {
        MigrationRecord record = new MigrationRecord();
        record.setSpeciesId(speciesId);
        record.setLatitude(latitude);
        record.setLongitude(longitude);
        record.setRecordDate(date);
        return record;
    }

    // lets tests run without a real database and lets us inspect what was inserted/updated.
    // lets tests run without a real database and lets us inspect what was inserted/updated.
    private static final class FakeSpeciesDAO implements SpeciesDAO {
        final List<Species> active = new ArrayList<>();
        final List<Species> inserted = new ArrayList<>();
        Species updated;
        int deactivatedId = -1;

        @Override public Optional<Species> findById(int id) {
            return active.stream().filter(species -> species.getSpeciesId() == id).findFirst();
        }
        @Override public List<Species> findAll() { return active; }
        @Override public List<Species> findAllIncludingInactive() { return findAll(); }   // NEW
        @Override public void insert(Species species) {
            species.setSpeciesId(active.size() + 1);
            active.add(species);
            inserted.add(species);
        }
        @Override public void update(Species species) { updated = species; }
        @Override public void deactivate(int speciesId) { deactivatedId = speciesId; }
    }

    // Optionally wraps a FakeSpeciesDAO so findActiveSpeciesOptions() can return species that
    // were created earlier in the same test.
    private static final class FakeMigrationRecordDAO implements MigrationRecordDAO {
        final FakeSpeciesDAO speciesDAO;
        final List<MigrationRecord> records = new ArrayList<>();
        MigrationRecord inserted;
        MigrationRecord updated;
        int deletedId = -1;

        FakeMigrationRecordDAO() { this(null); }
        FakeMigrationRecordDAO(FakeSpeciesDAO speciesDAO) { this.speciesDAO = speciesDAO; }

        @Override public List<MigrationRecord> findBySpeciesId(int speciesId) {
            return records.stream().filter(record -> record.getSpeciesId() == speciesId).toList();
        }
        @Override public List<MigrationRecord> findAll() { return List.copyOf(records); }
        @Override public void insert(MigrationRecord record) {
            record.setMigrationId(records.size() + 1);
            records.add(record);
            inserted = record;
        }
        @Override public void update(MigrationRecord record) { updated = record; }
        @Override public void delete(int migrationId) {
            records.removeIf(record -> record.getMigrationId() == migrationId);
            deletedId = migrationId;
        }
        @Override public List<SpeciesOption> findActiveSpeciesOptions() {
            // With no species DAO, pretend species 3 (used by these tests) is active   // NEW
            if (speciesDAO == null) return List.of(new SpeciesOption(3, "Test species")); // NEW (replaces "return List.of();")
            return speciesDAO.active.stream()
                    .filter(Species::isActive)
                    .map(species -> new SpeciesOption(species.getSpeciesId(), species.getCommonName()))
                    .toList();
        }
    }
}
