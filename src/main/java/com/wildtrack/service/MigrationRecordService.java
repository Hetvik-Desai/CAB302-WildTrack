package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.model.MigrationRecord;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Validates and persists the migration records maintained by an Admin.
 * Create and update share the same validate() method
 */
public class MigrationRecordService {
    // STRICT resolver rejects impossible dates like 31-02-2024 instead of silently rolling them
    // over to 02-03-2024, which the default resolver would do.
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final MigrationRecordDAO migrationDAO;

    public MigrationRecordService(MigrationRecordDAO migrationDAO) {
        this.migrationDAO = migrationDAO;
    }

    // requiresId=false: a new record has no migrationId yet, so it's not checked.
    public void createRecord(MigrationRecord record) {
        validate(record, false);
        migrationDAO.insert(record);
    }

    // requiresId=true: an existing record must already have a valid migrationId
    // so the DAO knows which row to update.
    public void updateRecord(MigrationRecord record) {
        validate(record, true);
        migrationDAO.update(record);
    }

    // No requiresId flag needed here since the id is passed directly rather
    // than pulled off a MigrationRecord object.
    public void deleteRecord(int migrationId) {
        if (migrationId <= 0) throw new IllegalArgumentException("Select a migration record to delete.");
        migrationDAO.delete(migrationId);
    }

    // Runs all business-rule checks in order (null/id checks, latitude/longitude range, date format, sequence order, active species)
    // (trim date, blank-to-null region/notes) as a side effect once validation passes.
    private void validate(MigrationRecord record, boolean requiresId) {
        if (record == null) throw new IllegalArgumentException("Enter the migration record details.");
        if (requiresId && record.getMigrationId() <= 0)
            throw new IllegalArgumentException("Select a migration record to edit.");
        if (record.getSpeciesId() <= 0) throw new IllegalArgumentException("Choose the species for this migration record.");

        // Valid Earth latitude/longitude ranges - also guards against Infinity from bad parsing upstream via Double.isFinite().
        if (!Double.isFinite(record.getLatitude()) || record.getLatitude() < -90 || record.getLatitude() > 90)
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        if (!Double.isFinite(record.getLongitude()) || record.getLongitude() < -180 || record.getLongitude() > 180)
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        if (record.getRecordDate() == null || record.getRecordDate().isBlank())
            throw new IllegalArgumentException("Record date is required.");

        // Actual parse attempt against the strict dd-MM-yyyy format defined;
        // any malformed or impossible date lands here as a DateTimeParseException,
        // which we translate into a plain-language message for the UI.
        try {
            LocalDate.parse(record.getRecordDate().trim(), DATE_FORMAT);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Enter a real date in dd-MM-yyyy format.");
        }
        if (record.getSequenceOrder() != null && record.getSequenceOrder() < 0)
            throw new IllegalArgumentException("Sequence order must be zero or greater.");

        // NEW (US-A11): a migration record must belong to a species that exists and is still active
        boolean speciesIsActive = migrationDAO.findActiveSpeciesOptions().stream()
                .anyMatch(option -> option.getSpeciesId() == record.getSpeciesId());
        if (!speciesIsActive)
            throw new IllegalArgumentException("That species is inactive or no longer exists. Choose an active species.");

        // Reached only if every check above passed: normalise the record
        // in place so the DAO always receives clean data (trimmed date, blank optional fields stored as null rather than "").
        record.setRecordDate(record.getRecordDate().trim());
        record.setRegion(blankToNull(record.getRegion()));
        record.setNotes(blankToNull(record.getNotes()));
    }

    // Used above to store empty optional fields as null rather than ""
    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
