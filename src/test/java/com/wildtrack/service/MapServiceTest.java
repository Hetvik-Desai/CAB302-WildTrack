package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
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

    //Date order, not sequence order as records span over years
    @Test
    void routeIsReturnedInDateOrder() {
        List<MigrationRecord> route = new MapService().getRouteForSpecies(1);
        assertFalse(route.isEmpty());
        for (int i = 1; i < route.size(); i++) {
            LocalDate previous = route.get(i - 1).getParsedDate();
            LocalDate current = route.get(i).getParsedDate();
            assertFalse(current.isBefore(previous));
        }
    }

    @Test
    void unknownSpeciesReturnsEmptyRoute() {
        assertTrue(new MapService().getRouteForSpecies(999).isEmpty());
    }

    @Test
    void routeContainsRequestedSpecies() {
        List<MigrationRecord> route = new MapService().getRouteForSpecies(1);
        for (MigrationRecord record : route) {
            assertEquals(1, record.getSpeciesId());
        }
    }
}