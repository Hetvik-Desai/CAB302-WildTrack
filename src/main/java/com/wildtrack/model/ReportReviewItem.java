package com.wildtrack.model;

/**
 * Read-only view model for the Admin reported-content queue (US-A09).
 *
 * A report only stores IDs for the sighting and reporter. This object combines
 * the report, submitted sighting, usernames and species name so the Admin can
 * review the content before choosing a moderation outcome.
 *
 * It is not stored in the database. The service builds it on demand by joining
 * data from several DAOs, which keeps the UI free of lookup logic. All fields
 * are final, so an item cannot be changed after it is created; any moderation
 * change has to go through the service and the underlying Report/Sighting.
 */
public class ReportReviewItem {

    // --- Report details ---
    private final int reportId;
    private final int sightingId;
    /** Display name of the reporter (or a placeholder for system/anonymous reports). */
    private final String reportedByUsername;
    private final String reason;

    // --- Details of the reported sighting, shown so the Admin can judge it ---
    private final String speciesCommonName;
    /** Display name of the user who submitted the sighting being reported. */
    private final String submittedByUsername;
    private final double latitude;
    private final double longitude;
    private final String sightedAt;
    private final String sightingDescription;
    /** Moderation status of the sighting itself (for example PENDING or REJECTED). */
    private final String sightingStatus;

    // --- Report lifecycle ---
    /** Status of the report (OPEN or RESOLVED), separate from the sighting's status. */
    private final String reportStatus;

    /**
     * Creates an immutable review item from already-resolved display values.
     * The service converts IDs to names beforehand, so this class holds text
     * ready to show rather than foreign keys.
     */
    public ReportReviewItem(int reportId, int sightingId, String reportedByUsername, String reason,
                            String speciesCommonName, String submittedByUsername, double latitude,
                            double longitude, String sightedAt, String sightingDescription,
                            String sightingStatus, String reportStatus) {
        this.reportId = reportId;
        this.sightingId = sightingId;
        this.reportedByUsername = reportedByUsername;
        this.reason = reason;
        this.speciesCommonName = speciesCommonName;
        this.submittedByUsername = submittedByUsername;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sightedAt = sightedAt;
        this.sightingDescription = sightingDescription;
        this.sightingStatus = sightingStatus;
        this.reportStatus = reportStatus;
    }

    // Getters only (no setters), because this is a read-only view model.

    public int getReportId() { return reportId; }
    public int getSightingId() { return sightingId; }
    public String getReportedByUsername() { return reportedByUsername; }
    public String getReason() { return reason; }
    public String getSpeciesCommonName() { return speciesCommonName; }
    public String getSubmittedByUsername() { return submittedByUsername; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getSightedAt() { return sightedAt; }
    public String getSightingDescription() { return sightingDescription; }
    public String getSightingStatus() { return sightingStatus; }
    public String getReportStatus() { return reportStatus; }
}