package com.wildtrack.model;

public class Sighting {

    private int sightingId;
    private int userId;
    private int speciesId;
    private double latitude;
    private double longitude;
    private String sightedAt;
    private String description;
    private String status;

    public Sighting() {
    }

    public Sighting(int sightingId, int userId, int speciesId, double latitude, double longitude,
                    String sightedAt, String description, String status) {
        this.sightingId = sightingId;
        this.userId = userId;
        this.speciesId = speciesId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sightedAt = sightedAt;
        this.description = description;
        this.status = status;
    }

    public int getSightingId() { return sightingId; }
    public void setSightingId(int sightingId) { this.sightingId = sightingId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getSpeciesId() { return speciesId; }
    public void setSpeciesId(int speciesId) { this.speciesId = speciesId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getSightedAt() { return sightedAt; }
    public void setSightedAt(String sightedAt) { this.sightedAt = sightedAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}