    package com.wildtrack.service;

    import com.wildtrack.model.MigrationAlert;
    import com.wildtrack.model.MigrationRecord;
    import org.junit.jupiter.api.BeforeEach;
    import org.junit.jupiter.api.Test;

    import java.util.ArrayList;
    import java.util.List;

    import static org.junit.jupiter.api.Assertions.assertEquals;
    import static org.junit.jupiter.api.Assertions.assertTrue;

    /**
     * Tests for MigrationPatternAnalyzer, using its default detectors.
     * These tests check the results: given a set of migration records, does the analyzer
     * report the right alerts (timing or route changes) and avoid false alerts or crashes
     * (e.g. only one year of data, tiny changes, missing years, bad dates)?
     *
     * This file was written before the analyzer was split into separate detectors (Strategy pattern)
     * and is kept unchanged to show the default behaviour did not change.
     * MigrationPatternAnalyzerDetectorsTest covers the new design: how the analyzer
     * runs whichever detectors it is given.
     */
    class MigrationPatternAnalyzerTest {

        private MigrationPatternAnalyzer analyzer;

        @BeforeEach
        void setUp() {
            analyzer = new MigrationPatternAnalyzer();
        }

        // Small helper so each test doesn't have to repeat the setter calls.
        private MigrationRecord newRecord(String date, double lat, double lon) {
            MigrationRecord record = new MigrationRecord();
            record.setRecordDate(date);
            record.setLatitude(lat);
            record.setLongitude(lon);
            return record;
        }

        @Test
        void noAlerts_whenOnlyOneYearOfData() {
            List<MigrationRecord> records = List.of(
                    newRecord("10-03-2023", 10.0, 20.0),
                    newRecord("15-03-2023", 10.1, 20.1)
            );

            List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", records);

            assertTrue(alerts.isEmpty());
        }

        @Test
        void noAlerts_whenPatternBarelyChanges() {
            List<MigrationRecord> records = List.of(
                    newRecord("10-03-2023", 10.0, 20.0),
                    newRecord("11-03-2024", 10.05, 20.05) // basically the same time and place
            );

            List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", records);

            assertTrue(alerts.isEmpty());
        }

        @Test
        void timingAlert_whenArrivalDayShiftsALot() {
            List<MigrationRecord> records = List.of(
                    newRecord("01-03-2023", 10.0, 20.0),
                    newRecord("01-04-2024", 10.0, 20.0) // same place, a month later in the year
            );

            List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", records);

            assertEquals(1, alerts.size());
            assertEquals(MigrationAlert.AlertType.TIMING_SHIFT, alerts.get(0).getAlertType());
        }

        @Test
        void routeAlert_whenAverageLocationJumpsFar() {
            List<MigrationRecord> records = List.of(
                    newRecord("01-03-2023", 10.0, 20.0),
                    newRecord("02-03-2024", 40.0, 60.0) // same time of year, very different place
            );

            List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", records);

            assertEquals(1, alerts.size());
            assertEquals(MigrationAlert.AlertType.ROUTE_SHIFT, alerts.get(0).getAlertType());
        }

        @Test
        void noComparison_whenYearsAreNotConsecutive() {
            // 2022 and 2024 both have data, but 2023 is missing - this should NOT be compared,
            // otherwise a missing year gets treated as if it were a real, gradual change (US-R10).
            List<MigrationRecord> records = List.of(
                    newRecord("01-03-2022", 10.0, 20.0),
                    newRecord("01-03-2024", 40.0, 60.0)
            );

            List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", records);

            assertTrue(alerts.isEmpty());
        }

        @Test
        void recordsWithBadDates_areIgnoredNotCrashed() {
            List<MigrationRecord> records = new ArrayList<>();
            records.add(newRecord("not-a-date", 10.0, 20.0));
            records.add(newRecord("01-03-2023", 10.0, 20.0));

            // Should not throw - and with only one usable year, there's nothing to compare anyway.
            List<MigrationAlert> alerts = analyzer.analyze(1, "Test Species", records);

            assertTrue(alerts.isEmpty());
        }
    }