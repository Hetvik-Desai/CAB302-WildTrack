package com.wildtrack.service;

import com.wildtrack.model.Sighting;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MapServiceTest {

    @Test
    void returnsAllSightings() {
        List<Sighting> result = new MapService().getAllSightings();
        assertEquals(6, result.size());
    }

    @Test
    void allCoordinatesAreValid() {
        for (Sighting s : new MapService().getAllSightings()) {
            assertTrue(s.getLatitude() >= -90 && s.getLatitude() <= 90);
            assertTrue(s.getLongitude() >= -180 && s.getLongitude() <= 180);
        }
    }
}