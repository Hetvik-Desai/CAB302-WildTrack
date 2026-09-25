package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.model.MigrationRecord;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/** Validates and persists the migration records maintained by an Admin. */
public class MigrationRecordService {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final MigrationRecordDAO migrationDAO;

    public MigrationRecordService(MigrationRecordDAO migrationDAO) {
        this.migrationDAO = migrationDAO;
    }

    public void createRecord(MigrationRecord record) {
        validate(record, false);
        migrationDAO.insert(record);
    }

    public void updateRecord(MigrationRecord record) {
        validate(record, true);
        migrationDAO.update(record);
    }

    public void deleteRecord(int migrationId) {
        if (migrationId <= 0) throw new IllegalArgumentException("Select a migration record to delete.");
        migrationDAO.delete(migrationId);
    }

    private void validate(MigrationRecord record, boolean requiresId) {
        if (record == null) throw new IllegalArgumentException("Enter the migration record details.");
        if (requiresId && record.getMigrationId() <= 0)
            throw new IllegalArgumentException("Select a migration record to edit.");
        if (record.getSpeciesId() <= 0) throw new IllegalArgumentException("Choose the species for this migration record.");
        if (!Double.isFinite(record.getLatitude()) || record.getLatitude() < -90 || record.getLatitude() > 90)
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        if (!Double.isFinite(record.getLongitude()) || record.getLongitude() < -180 || record.getLongitude() > 180)
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        if (record.getRecordDate() == null || record.getRecordDate().isBlank())
            throw new IllegalArgumentException("Record date is required.");
        try {
            LocalDate.parse(record.getRecordDate().trim(), DATE_FORMAT);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Enter a real date in dd-MM-yyyy format.");
        }
        if (record.getSequenceOrder() != null && record.getSequenceOrder() < 0)
            throw new IllegalArgumentException("Sequence order must be zero or greater.");
        record.setRecordDate(record.getRecordDate().trim());
        record.setRegion(blankToNull(record.getRegion()));
        record.setNotes(blankToNull(record.getNotes()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
