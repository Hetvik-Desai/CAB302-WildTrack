package com.wildtrack.service.integrity;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Species;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Integrity rule (US-A11): finds migration records that belong to a species
 * that is deactivated or no longer exists.
 * A deactivated species keeps its records on purpose (soft delete), so those are
 * reported as "review" items for the admin, not as errors.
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

    @Override
    public List<IntegrityIssue> check() {
        // Look species up by id once, instead of querying inside the loop
        Map<Integer, Species> speciesById = new HashMap<>();
        for (Species species : speciesDAO.findAllIncludingInactive()) {
            speciesById.put(species.getSpeciesId(), species);
        }

        List<IntegrityIssue> issues = new ArrayList<>();
        for (MigrationRecord record : migrationDAO.findAll()) {
            Species owner = speciesById.get(record.getSpeciesId());
            if (owner == null) {
                issues.add(new IntegrityIssue(getName(), record.getMigrationId(),
                        "Migration record " + record.getMigrationId()
                                + " points to species id " + record.getSpeciesId()
                                + ", which does not exist."));
            } else if (!owner.isActive()) {
                issues.add(new IntegrityIssue(getName(), record.getMigrationId(),
                        "Migration record " + record.getMigrationId()
                                + " belongs to " + owner.getCommonName()
                                + ", which is deactivated. Review or reassign it."));
            }
        }
        return issues;
    }
}