package com.wildtrack.service.integrity;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SpeciesDAO;

import java.util.List;

/**
 * Integrity rule (US-A11): finds migration records that belong to a species
 * that is deactivated or no longer exists.
 */
public class MigrationSpeciesRule implements IntegrityRule {

    private final MigrationRecordDAO migrationDAO;
    private final SpeciesDAO speciesDAO;

    public MigrationSpeciesRule(MigrationRecordDAO migrationDAO, SpeciesDAO speciesDAO) {
        this.migrationDAO = migrationDAO;
        this.speciesDAO = speciesDAO;
    }

    @Override
    public String getName() {
        return "Migration records and species";
    }

    // Not implemented yet - added so the tests can run and fail (red step).
    @Override
    public List<IntegrityIssue> check() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
