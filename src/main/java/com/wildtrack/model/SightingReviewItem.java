package com.wildtrack.model;

/**
 * Read-only view model for the Admin sighting review queue (US-A08).
 *
 * A normal Sighting only stores foreign keys for the submitting user and species.
 * This object adds the human-readable names an Admin needs while reviewing
 * submitted sightings, without changing the underlying database entity.
 */
public class SightingReviewItem {

    private final int sightingId;
    private final String submittedByUsername;
    private final String speciesCommonName;
    private final double latitude;
    private final double longitude;
    private final String sightedAt;
    private final String description;
    private final String status;

    public SightingReviewItem(int sightingId, String submittedByUsername, String speciesCommonName, double latitude, double longitude, String sightedAt, String description, String status) {
        this.sightingId = sightingId;
        this.submittedByUsername = submittedByUsername;
        this.speciesCommonName = speciesCommonName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sightedAt = sightedAt;
        this.description = description;
        this.status = status;
    }

    public int getSightingId() {
        return sightingId;
    }

    public String getSubmittedByUsername() {
        return submittedByUsername;
    }

    public String getSpeciesCommonName() {
        return speciesCommonName;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getSightedAt() {
        return sightedAt;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }
}
