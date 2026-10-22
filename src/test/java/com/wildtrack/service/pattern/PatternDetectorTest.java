package com.wildtrack.service.pattern;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests each PatternDetector on its own (US-R10), without going through the analyzer.
 */
class PatternDetectorTest {

    private MigrationRecord newRecord(String date, double lat, double lon) {
        MigrationRecord record = new MigrationRecord();
        record.setRecordDate(date);
        record.setLatitude(lat);
        record.setLongitude(lon);
        return record;
    }

    // ---------------------------------------------------------------- timing

    @Test
    void timingDetector_returnsEmpty_whenShiftIsUnderThreshold() {
        Optional<MigrationAlert> alert = new TimingShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("01-03-2023", 10.0, 20.0)),
                List.of(newRecord("05-03-2024", 10.0, 20.0))); // 4 days apart

        assertTrue(alert.isEmpty());
    }

    @Test
    void timingDetector_returnsAlert_whenArrivalMovesALot() {
        Optional<MigrationAlert> alert = new TimingShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("01-03-2023", 10.0, 20.0)),
                List.of(newRecord("01-04-2024", 10.0, 20.0))); // about a month later

        assertTrue(alert.isPresent());
        assertEquals(MigrationAlert.AlertType.TIMING_SHIFT, alert.get().getAlertType());
        assertEquals(2023, alert.get().getEarlierYear());
        assertEquals(2024, alert.get().getLaterYear());
    }

    @Test
    void timingDetector_usesEarliestRecordOfEachYear() {
        // The later year has a record on 02-03 and another on 01-06; only the earliest should count.
        Optional<MigrationAlert> alert = new TimingShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("01-03-2023", 10.0, 20.0)),
                List.of(newRecord("01-06-2024", 10.0, 20.0), newRecord("02-03-2024", 10.0, 20.0)));

        assertTrue(alert.isEmpty());
    }

    @Test
    void timingDetector_returnsEmpty_whenDatesCannotBeParsed() {
        Optional<MigrationAlert> alert = new TimingShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("not-a-date", 10.0, 20.0)),
                List.of(newRecord("01-04-2024", 10.0, 20.0)));

        assertTrue(alert.isEmpty());
    }

    // ----------------------------------------------------------------- route

    @Test
    void routeDetector_returnsEmpty_whenLocationBarelyMoves() {
        Optional<MigrationAlert> alert = new RouteShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("01-03-2023", 10.0, 20.0)),
                List.of(newRecord("01-03-2024", 10.05, 20.05)));

        assertTrue(alert.isEmpty());
    }

    @Test
    void routeDetector_returnsAlert_whenAverageLocationJumpsFar() {
        Optional<MigrationAlert> alert = new RouteShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("01-03-2023", 10.0, 20.0)),
                List.of(newRecord("01-03-2024", 40.0, 60.0)));

        assertTrue(alert.isPresent());
        assertEquals(MigrationAlert.AlertType.ROUTE_SHIFT, alert.get().getAlertType());
    }

    @Test
    void routeDetector_comparesAverageLocation_notIndividualRecords() {
        // Two far-apart records in the later year average out to the same place as the earlier year.
        Optional<MigrationAlert> alert = new RouteShiftDetector().detect(1, "Test Species", 2023, 2024,
                List.of(newRecord("01-03-2023", 10.0, 20.0)),
                List.of(newRecord("01-03-2024", 9.0, 19.0), newRecord("02-03-2024", 11.0, 21.0)));

        assertTrue(alert.isEmpty());
    }
}
