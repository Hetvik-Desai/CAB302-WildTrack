package com.wildtrack.model;

import java.time.LocalDateTime;

public class Sighting {
    private final int id;
    private final int animalId;
    private final double latitude;
    private final double longitude;
    private final LocalDateTime observedAt;

    public Sighting(int id, int animalId, double latitude,
                    double longitude, LocalDateTime observedAt) {
        this.id = id;
        this.animalId = animalId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.observedAt = observedAt;
    }

    public int getId() { return id; }
    public int getAnimalId() { return animalId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public LocalDateTime getObservedAt() { return observedAt; }
}