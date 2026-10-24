package com.wildtrack.model;

/**
 * One notable change detected in a species' migration pattern (e.g. a timing or route shift).
 * Alerts are not stored in the database. MigrationPatternAnalyzer builds them fresh each time
 * for the alerts panel on the Migration History screen.
 */
public class MigrationAlert {

    /** The two kinds of notable change we currently look for. */
    public enum AlertType {
        TIMING_SHIFT,
        ROUTE_SHIFT
    }

    private final int speciesId;
    private final String speciesName;
    private final AlertType alertType;
    private final String message;
    private final int earlierYear;
    private final int laterYear;

    public MigrationAlert(int speciesId, String speciesName, AlertType alertType,
                          String message, int earlierYear, int laterYear) {
        this.speciesId = speciesId;
        this.speciesName = speciesName;
        this.alertType = alertType;
        this.message = message;
        this.earlierYear = earlierYear;
        this.laterYear = laterYear;
    }

    public int getSpeciesId() {
        return speciesId;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public String getMessage() {
        return message;
    }

    public int getEarlierYear() {
        return earlierYear;
    }

    public int getLaterYear() {
        return laterYear;
    }

    /** Short label for the alert type, shown on the Alerts screen. */
    public String getAlertTypeLabel() {
        switch (alertType) {
            case TIMING_SHIFT:
                return "Timing change";
            case ROUTE_SHIFT:
                return "Route change";
            default:
                return "Pattern change";
        }
    }
}
