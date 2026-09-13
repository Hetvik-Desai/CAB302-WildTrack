package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapServiceTest {

    @Test
    void allCoordinatesAreValid() {
        for (MigrationRecord r : new MapService().getAllRecords()) {
            assertTrue(r.getLatitude() >= -90 && r.getLatitude() <= 90);
            assertTrue(r.getLongitude() >= -180 && r.getLongitude() <= 180);
        }
    }

    @Test
    void routeIsReturnedInSequenceOrder() {
        List<MigrationRecord> route = new MapService().getRouteForSpecies(1);
        assertFalse(route.isEmpty());
        for (int i = 1; i < route.size(); i++) {
            assertTrue(route.get(i).getSequenceOrder() > route.get(i - 1).getSequenceOrder());
        }
    }

    @Test
    void unknownSpeciesReturnsEmptyRoute() {
        assertTrue(new MapService().getRouteForSpecies(999).isEmpty());
    }
}