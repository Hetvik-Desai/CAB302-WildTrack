package com.wildtrack.service;

import com.wildtrack.dao.SqliteSightingDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.Sighting;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SightingServiceTest {

    private final SightingService sightingService =
            new SightingService(new SqliteSightingDAO(DatabaseConnection.getInstance()));

    @Test
    void logSighting_withInvalidSpeciesId_throwsException() {
        Sighting sighting = new Sighting();
        sighting.setSpeciesId(0);
        sighting.setLatitude(10);
        sighting.setLongitude(10);
        sighting.setSightedAt("2024-01-01");

        assertThrows(IllegalArgumentException.class, () -> sightingService.logSighting(sighting));
    }

    @Test
    void logSighting_withInvalidLatitude_throwsException() {
        Sighting sighting = new Sighting();
        sighting.setSpeciesId(1);
        sighting.setLatitude(999);
        sighting.setLongitude(10);
        sighting.setSightedAt("2024-01-01");

        assertThrows(IllegalArgumentException.class, () -> sightingService.logSighting(sighting));
    }

    @Test
    void logSighting_withMissingDate_throwsException() {
        Sighting sighting = new Sighting();
        sighting.setSpeciesId(1);
        sighting.setLatitude(10);
        sighting.setLongitude(10);
        sighting.setSightedAt("");

        assertThrows(IllegalArgumentException.class, () -> sightingService.logSighting(sighting));
    }
}