package com.wildtrack.service;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.service.pattern.PatternDetector;
import com.wildtrack.service.pattern.RouteShiftDetector;
import com.wildtrack.service.pattern.TimingShiftDetector;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that MigrationPatternAnalyzer works with different sets of pattern detectors (Strategy pattern).
 * Each detector checks for one kind of change (e.g. timing or route), and the analyzer runs whichever
 * detectors it is given. These tests check that:
 * - the default analyzer reports both timing and route changes,
 * - the analyzer only runs the detectors it is given,
 * - a new detector can be added without changing the analyzer.
 */
class MigrationPatternAnalyzerDetectorsTest {

    private MigrationRecord newRecord(String date, double lat, double lon) {
        MigrationRecord record = new MigrationRecord();
        record.setRecordDate(date);
        record.setLatitude(lat);
        record.setLongitude(lon);
        return record;
    }

    // Both a timing shift (about a month) and a route shift (far away) between 2023 and 2024.
    private List<MigrationRecord> recordsWithBothShifts() {
        return List.of(
                newRecord("01-03-2023", 10.0, 20.0),
                newRecord("01-04-2024", 40.0, 60.0));
    }

    @Test
    void defaultAnalyzer_reportsTimingThenRoute() {
        List<MigrationAlert> alerts = new MigrationPatternAnalyzer().analyze(1, "Test Species", recordsWithBothShifts());

        assertEquals(2, alerts.size());
        assertEquals(MigrationAlert.AlertType.TIMING_SHIFT, alerts.get(0).getAlertType());
        assertEquals(MigrationAlert.AlertType.ROUTE_SHIFT, alerts.get(1).getAlertType());
    }

    @Test
    void analyzer_withOnlyTimingDetector_neverReportsRouteShift() {
        MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer(List.of(new TimingShiftDetector()));

        List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", recordsWithBothShifts());

        assertEquals(1, alerts.size());
        assertEquals(MigrationAlert.AlertType.TIMING_SHIFT, alerts.get(0).getAlertType());
    }

    @Test
    void analyzer_withOnlyRouteDetector_neverReportsTimingShift() {
        MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer(List.of(new RouteShiftDetector()));

        List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", recordsWithBothShifts());

        assertEquals(1, alerts.size());
        assertEquals(MigrationAlert.AlertType.ROUTE_SHIFT, alerts.get(0).getAlertType());
    }

    @Test
    void analyzer_withNoDetectors_reportsNothing() {
        MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer(List.of());

        assertTrue(analyzer.analyze(1, "Test Species", recordsWithBothShifts()).isEmpty());
    }

    @Test
    void analyzer_runsANewDetector_withoutAnyChangeToTheAnalyzer() {
        // A brand-new kind of check, written here in the test: it records which years it was asked to compare.
        // the point of the refactor - a new alert type needs a new class, not an edit to the analyzer.
        PatternDetector alwaysAlerts = (speciesId, speciesName, earlierYear, laterYear, earlierRecords, laterRecords) ->
                Optional.of(new MigrationAlert(speciesId, speciesName, MigrationAlert.AlertType.TIMING_SHIFT,
                        "custom detector ran for " + earlierYear + " -> " + laterYear, earlierYear, laterYear));

        MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer(List.of(alwaysAlerts));

        List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", List.of(
                newRecord("01-03-2023", 10.0, 20.0),
                newRecord("01-03-2024", 10.0, 20.0)));

        assertEquals(1, alerts.size());
        assertEquals("custom detector ran for 2023 -> 2024", alerts.get(0).getMessage());
    }

    @Test
    void analyzer_neverCallsDetectors_whenYearsAreNotConsecutive() {
        int[] calls = {0};
        PatternDetector counting = (speciesId, speciesName, earlierYear, laterYear, earlierRecords, laterRecords) -> {
            calls[0]++;
            return Optional.empty();
        };

        new MigrationPatternAnalyzer(List.of(counting)).analyze(1, "Test Species", List.of(
                newRecord("01-03-2022", 10.0, 20.0),
                newRecord("01-03-2024", 10.0, 20.0))); // 2023 missing

        assertEquals(0, calls[0]);
    }
}
