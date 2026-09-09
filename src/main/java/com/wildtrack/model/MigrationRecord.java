package com.wildtrack.model;

import java.time.LocalDate;

/**
 * A migration record is a single point in a species' migration route, from the migration_records table.
 */
public class MigrationRecord {
    private final int migrationId;
    private final int speciesId;
    private final String region;
    private final double latitude;
    private final double longitude;
    private final LocalDate recordDate;
    private final int sequenceOrder;
    private final String notes;

    public MigrationRecord(int migrationId, int speciesId, String region, double latitude, double longitude, LocalDate recordDate, int sequenceOrder, String notes) {
        this.migrationId = migrationId;
        this.speciesId = speciesId;
        this.region = region;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recordDate = recordDate;
        this.sequenceOrder = sequenceOrder;
        this.notes = notes;
    }

    public int getMigrationId() { return migrationId; }
    public int getSpeciesId() { return speciesId; }
    public String getRegion() { return region; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public LocalDate getRecordDate() { return recordDate; }
    public int getSequenceOrder() { return sequenceOrder; }
    public String getNotes() { return notes; }
}