package com.wildtrack.service;

import com.wildtrack.dao.SightingDAO;
import com.wildtrack.model.Sighting;

import java.util.List;
import java.util.Optional;

public class SightingService {

    private final SightingDAO sightingDAO;

    public SightingService(SightingDAO sightingDAO) {
        this.sightingDAO = sightingDAO;
    }

    public List<Sighting> getAllSightings() {
        return sightingDAO.findAll();
    }

    public List<Sighting> getSightingsByUser(int userId) {
        return sightingDAO.findByUserId(userId);
    }

    public Optional<Sighting> getSightingById(int id) {
        return sightingDAO.findById(id);
    }

    public void logSighting(Sighting sighting) {
        validateSighting(sighting);
        sighting.setStatus("PENDING");
        sightingDAO.insert(sighting);
    }

    private void validateSighting(Sighting sighting) {
        if (sighting.getSpeciesId() <= 0) {
            throw new IllegalArgumentException("A species must be selected.");
        }
        if (sighting.getLatitude() < -90 || sighting.getLatitude() > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        if (sighting.getLongitude() < -180 || sighting.getLongitude() > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }
        if (sighting.getSightedAt() == null || sighting.getSightedAt().isBlank()) {
            throw new IllegalArgumentException("A sighting date must be provided.");
        }
    }

    public void deleteSighting(int sightingId) {
        sightingDAO.delete(sightingId);
    }
}