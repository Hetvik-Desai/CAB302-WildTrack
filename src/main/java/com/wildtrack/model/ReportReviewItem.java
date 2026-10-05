package com.wildtrack.model;

/**
 * Read-only view model for the Admin reported-content queue (US-A09).
 *
 * A report only stores IDs for the sighting and reporter. This object combines
 * the report, submitted sighting, usernames and species name so the Admin can
 * review the content before choosing a moderation outcome.
 */
public class ReportReviewItem {

    private final int reportId;
    private final int sightingId;
    private final String reportedByUsername;
    private final String reason;
    private final String speciesCommonName;
    private final String submittedByUsername;
    private final double latitude;
    private final double longitude;
    private final String sightedAt;
    private final String sightingDescription;
    private final String sightingStatus;
    private final String reportStatus;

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
