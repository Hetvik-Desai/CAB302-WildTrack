package com.wildtrack.service.integrity;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Species;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for US-A11: MigrationSpeciesRule reports migration records whose species
 * is deactivated or missing. Species 1 is active, species 2 is deactivated,
 * and species 99 does not exist at all.
 */
class MigrationSpeciesRuleTest {

    private StubSpeciesDAO speciesDAO;
    private StubMigrationDAO migrationDAO;
    private MigrationSpeciesRule rule;

    @BeforeEach
    void setUp() {
        speciesDAO = new StubSpeciesDAO();
        speciesDAO.all.add(new Species(1, "Humpback whale", "Megaptera novaeangliae", null, null, null, null, true));
        speciesDAO.all.add(new Species(2, "Blue whale", "Balaenoptera musculus", null, null, null, null, false));
        migrationDAO = new StubMigrationDAO();
        rule = new MigrationSpeciesRule(migrationDAO, speciesDAO);
    }

    private void addRecord(int migrationId, int speciesId) {
        MigrationRecord record = new MigrationRecord();
        record.setMigrationId(migrationId);
        record.setSpeciesId(speciesId);
        migrationDAO.records.add(record);
    }

    @Test
    void noRecordsMeansNoIssues() {
        assertTrue(rule.check().isEmpty());
    }

    @Test
    void recordsOfActiveSpeciesAreNotReported() {
        addRecord(10, 1);
        addRecord(11, 1);

        assertTrue(rule.check().isEmpty());
    }

    @Test
    void recordOfDeactivatedSpeciesIsReported() {
        addRecord(10, 2);

        List<IntegrityIssue> issues = rule.check();

        assertEquals(1, issues.size());
        assertEquals(10, issues.get(0).recordId());
        assertTrue(issues.get(0).message().contains("Blue whale"));
    }

    @Test
    void recordOfMissingSpeciesIsReported() {
        addRecord(11, 99);

        List<IntegrityIssue> issues = rule.check();

        assertEquals(1, issues.size());
        assertEquals(11, issues.get(0).recordId());
        assertTrue(issues.get(0).message().contains("99"));
    }

    @Test
    void onlyProblemRecordsAreReported() {
        addRecord(10, 2);   // deactivated species
        addRecord(11, 99);  // missing species
        addRecord(12, 1);   // fine

        List<IntegrityIssue> issues = rule.check();

        assertEquals(2, issues.size());
        assertTrue(issues.stream().noneMatch(i -> i.recordId() == 12));
    }

    @Test
    void issuesCarryTheRuleName() {
        addRecord(10, 2);

        IntegrityIssue issue = rule.check().get(0);

        assertFalse(rule.getName().isBlank());
        assertEquals(rule.getName(), issue.ruleName());
    }

    // Stub DAOs: just lists, no database
    private static class StubSpeciesDAO implements SpeciesDAO {
        final List<Species> all = new ArrayList<>();

        @Override public Optional<Species> findById(int id) {
            return all.stream().filter(s -> s.getSpeciesId() == id && s.isActive()).findFirst();
        }
        @Override public List<Species> findAll() { return all.stream().filter(Species::isActive).toList(); }
        @Override public List<Species> findAllIncludingInactive() { return new ArrayList<>(all); }
        @Override public void insert(Species species) { }
        @Override public void update(Species species) { }
        @Override public void deactivate(int speciesId) { }
    }

    private static class StubMigrationDAO implements MigrationRecordDAO {
        final List<MigrationRecord> records = new ArrayList<>();

        @Override public List<MigrationRecord> findBySpeciesId(int speciesId) { return new ArrayList<>(); }
        @Override public List<MigrationRecord> findAll() { return new ArrayList<>(records); }
        @Override public void insert(MigrationRecord record) { }
        @Override public void update(MigrationRecord record) { }
        @Override public void delete(int migrationId) { }
        @Override public List<SpeciesOption> findActiveSpeciesOptions() { return new ArrayList<>(); }
    }
}
