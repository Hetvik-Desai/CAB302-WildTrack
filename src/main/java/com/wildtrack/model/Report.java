package com.wildtrack.model;

/**
 * Represents one report raised against a submitted sighting.
 *
 * US-A09 uses this entity to track whether the report is still open, what
 * moderation decision was made, and when the Admin resolved it.
 */
public class Report {

    private int reportId;
    private int sightingId;
    private Integer reportedByUserId;
    private String reason;
    private String status;
    private String resolutionOutcome;
    private String resolutionNotes;
    private String createdAt;
    private String resolvedAt;

    public Report() {
    }

    public Report(int reportId, int sightingId, Integer reportedByUserId, String reason, String status,
                  String resolutionOutcome, String resolutionNotes, String createdAt, String resolvedAt) {
        this.reportId = reportId;
        this.sightingId = sightingId;
        this.reportedByUserId = reportedByUserId;
        this.reason = reason;
        this.status = status;
        this.resolutionOutcome = resolutionOutcome;
        this.resolutionNotes = resolutionNotes;
        this.createdAt = createdAt;
        this.resolvedAt = resolvedAt;
    }

    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }

    public int getSightingId() { return sightingId; }
    public void setSightingId(int sightingId) { this.sightingId = sightingId; }

    public Integer getReportedByUserId() { return reportedByUserId; }
    public void setReportedByUserId(Integer reportedByUserId) { this.reportedByUserId = reportedByUserId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getResolutionOutcome() { return resolutionOutcome; }
    public void setResolutionOutcome(String resolutionOutcome) { this.resolutionOutcome = resolutionOutcome; }

    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String resolvedAt) { this.resolvedAt = resolvedAt; }
}
