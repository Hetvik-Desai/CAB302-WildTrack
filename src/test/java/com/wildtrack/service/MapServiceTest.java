package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import com.wildtrack.dao.MigrationRecordDAO;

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

    @Test
    void regionsAreUnique() {
        List<String> regions = new MapService().getRegions();
        assertFalse(regions.isEmpty());
        //No duplicate regions
        for (int i = 0; i < regions.size(); i++) {
            for (int j = i + 1; j < regions.size(); j++) {
                assertNotEquals(regions.get(i), regions.get(j));
            }
        }
    }
    @Test
    void speciesInRegionAllHaveSameRegion() {
        MapService service = new MapService();
        String region = service.getRegions().get(0);
        List<MigrationRecordDAO.SpeciesOption> matching = service.getSpeciesInRegion(region);
        assertFalse(matching.isEmpty());

        //Every specie must have a record in the selected region
        for (MigrationRecordDAO.SpeciesOption s : matching) {
            boolean found = false;
            for (MigrationRecord r : service.getRouteForSpecies(s.getSpeciesId())) {
                if (region.equals(r.getRegion())) {
                    found = true;
                }
            }
            assertTrue(found);
        }
    }
}