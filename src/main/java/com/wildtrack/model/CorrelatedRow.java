package com.wildtrack.model;

public class CorrelatedRow {
    private final String region;
    private final String migrationDate;
    private final String environmentalDataDate;
    private final double value;
    private final String unit;

    public CorrelatedRow(String region, String migrationDate, String environmentalDataDate,
                          double value, String unit) {
        this.region = region;
        this.migrationDate = migrationDate;
        this.environmentalDataDate = environmentalDataDate;
        this.value = value;
        this.unit = unit;
    }

    public String getRegion() { return region; }
    public String getMigrationDate() { return migrationDate; }
    public String getEnvironmentalDataDate() { return environmentalDataDate; }
    public double getValue() { return value; }
    public String getUnit() { return unit; }
}
