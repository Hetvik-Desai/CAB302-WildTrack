package com.wildtrack.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class EnvironmentalData {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private int environmentalDataId;
    private String region;
    private String variableType;
    private double value;
    private String unit;
    private String recordedDate; // dd-MM-yyyy string, straight from DB

    //Getters and Setters
    public int getEnvironmentalDataId() { return environmentalDataId; }
    public void setEnvironmentalDataId(int environmentalDataId) { this.environmentalDataId = environmentalDataId; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getVariableType() { return variableType; }
    public void setVariableType(String variableType) { this.variableType = variableType; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getRecordedDate() { return recordedDate; }
    public void setRecordedDate(String recordedDate) { this.recordedDate = recordedDate; }

    public LocalDate getParsedDate() {
        try {
            return LocalDate.parse(recordedDate, DATE_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }
}
