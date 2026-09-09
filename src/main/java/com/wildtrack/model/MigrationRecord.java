package com.wildtrack.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * One row from migration_records - a single known location/point in a
 * species' migration route at a point in time.
 */
public class MigrationRecord {

    // The schema stores record_date as dd-MM-yyyy text (see seed data),
    // not ISO format, so anything that needs date order has to parse it
    // explicitly rather than relying on a string/SQL sort.
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private int migrationId;
    private int speciesId;
    private String region;
    private double latitude;
    private double longitude;
    private String recordDate;
    private Integer sequenceOrder; // nullable in the schema
    private String notes;
    private String createdAt;

    public MigrationRecord() {
    }

    // =====================================================================
    // Getters / Setters
    // =====================================================================

    public int getMigrationId() {
        return migrationId;
    }

    public void setMigrationId(int migrationId) {
        this.migrationId = migrationId;
    }

    public int getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(int speciesId) {
        this.speciesId = speciesId;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(String recordDate) {
        this.recordDate = recordDate;
    }

    public Integer getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(Integer sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // =====================================================================
    // Derived helpers
    // =====================================================================

    /**
     * Parses recordDate for sorting. Returns null instead of throwing if the
     * stored value is missing or malformed, so one bad row can be pushed to
     * the end and flagged rather than crashing the whole timeline (US-S04).
     */
    public LocalDate getParsedDate() {
        if (recordDate == null || recordDate.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(recordDate, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Human-readable date for the timeline table (e.g. "15 Jun 2023").
     * Falls back to the raw stored value if it can't be parsed, so a bad
     * row is still visible rather than silently dropped.
     */
    public String getDisplayDate() {
        LocalDate parsed = getParsedDate();
        return parsed != null ? parsed.format(DISPLAY_FORMAT) : "Unknown date (" + recordDate + ")";
    }
}
