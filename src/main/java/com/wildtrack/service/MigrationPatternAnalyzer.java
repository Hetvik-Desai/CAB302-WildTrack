package com.wildtrack.service;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationAlert.AlertType;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Sighting;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Looks at one species' migration history and works out if anything "notable" changed
 * from one year to the next (US-R10, US-R11).
 *
 * This only compares two years if BOTH years actually have migration records - a year
 * with no data is just skipped, never treated as "the species didn't move" (US-S04 / US-R10 AC).
 *
 * The thresholds below are a simple, defined rule the whole team can see and tweak -
 * they're not meant to be a perfect scientific model, just a clear, explainable trigger.
 */
public class MigrationPatternAnalyzer {

    // If a species arrives more than this many days earlier/later than last year, that's "notable".
    private static final int TIMING_THRESHOLD_DAYS = 10;

    // If a species' average location moves more than this many km year-on-year, that's "notable".
    private static final double ROUTE_THRESHOLD_KM = 200.0;

    // Average radius of the Earth, used by the distance calculation below.
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Builds the list of alerts for one species.
     *
     * @param speciesId   id of the species these records belong to
     * @param speciesName display name, only used to build readable alert messages
     * @param records     every migration record for this species (any order is fine)
     */
    public List<MigrationAlert> analyze(int speciesId, String speciesName, List<MigrationRecord> records) {
        List<MigrationAlert> alerts = new ArrayList<>();

        Map<Integer, List<MigrationRecord>> recordsByYear = groupByYear(records);
        List<Integer> years = new ArrayList<>(recordsByYear.keySet());

        for (int i = 0; i < years.size() - 1; i++) {
            int earlierYear = years.get(i);
            int laterYear = years.get(i + 1);

            // Only compare years that are directly next to each other (e.g. 2023 -> 2024).
            // A gap (e.g. 2022 -> 2024, with no 2023 data) is skipped - comparing across a
            // missing year would risk treating that gap itself as a real, gradual change.
            if (laterYear != earlierYear + 1) {
                continue;
            }

            List<MigrationRecord> earlierRecords = recordsByYear.get(earlierYear);
            List<MigrationRecord> laterRecords = recordsByYear.get(laterYear);

            checkTimingShift(speciesId, speciesName, earlierYear, laterYear, earlierRecords, laterRecords, alerts);
            checkRouteShift(speciesId, speciesName, earlierYear, laterYear, earlierRecords, laterRecords, alerts);
        }

        return alerts;
    }

    /**
     * Runs the normal migration-pattern analysis over citizen sighting data.
     *
     * US-A10 requires flagged/rejected sightings to be handled appropriately, so
     * only VERIFIED sightings are converted into analysis records. The original
     * sighting rows remain unchanged; this method just filters out unreliable
     * data before it can create false timing or route alerts.
     */
    public List<MigrationAlert> analyzeSightings(int speciesId, String speciesName, List<Sighting> sightings) {
        List<MigrationRecord> verifiedRecords = sightings.stream()
                .filter(sighting -> "VERIFIED".equals(sighting.getStatus()))
                .map(this::toMigrationRecord)
                .toList();

        return analyze(speciesId, speciesName, verifiedRecords);
    }

    // =====================================================================
    // Timing shift
    // =====================================================================

    /** Compares the earliest ("arrival") record of each year and flags a big shift in day-of-year. */
    private void checkTimingShift(int speciesId, String speciesName, int earlierYear, int laterYear,
                                  List<MigrationRecord> earlierRecords, List<MigrationRecord> laterRecords,
                                  List<MigrationAlert> alerts) {

        LocalDate earlierArrival = findEarliestDate(earlierRecords);
        LocalDate laterArrival = findEarliestDate(laterRecords);

        // If either year's dates couldn't be parsed, there's nothing reliable to compare.
        if (earlierArrival == null || laterArrival == null) {
            return;
        }

        int dayDifference = Math.abs(laterArrival.getDayOfYear() - earlierArrival.getDayOfYear());

        if (dayDifference >= TIMING_THRESHOLD_DAYS) {
            String direction = laterArrival.getDayOfYear() > earlierArrival.getDayOfYear() ? "later" : "earlier";
            String message = String.format(
                    "%s's first recorded sighting in %d was %d days %s than in %d.",
                    speciesName, laterYear, dayDifference, direction, earlierYear);

            alerts.add(new MigrationAlert(speciesId, speciesName, AlertType.TIMING_SHIFT, message, earlierYear, laterYear));
        }
    }

    /** Earliest (by parsed date) record in the list, or null if none of them have a usable date. */
    private LocalDate findEarliestDate(List<MigrationRecord> records) {
        LocalDate earliest = null;
        for (MigrationRecord record : records) {
            LocalDate parsed = record.getParsedDate();
            if (parsed != null && (earliest == null || parsed.isBefore(earliest))) {
                earliest = parsed;
            }
        }
        return earliest;
    }

    // =====================================================================
    // Route shift
    // =====================================================================

    /** Compares the average location of each year's records and flags a big jump in distance. */
    private void checkRouteShift(int speciesId, String speciesName, int earlierYear, int laterYear,
                                 List<MigrationRecord> earlierRecords, List<MigrationRecord> laterRecords,
                                 List<MigrationAlert> alerts) {

        double[] earlierCentre = averageLocation(earlierRecords);
        double[] laterCentre = averageLocation(laterRecords);

        double distanceKm = haversineDistanceKm(earlierCentre[0], earlierCentre[1], laterCentre[0], laterCentre[1]);

        if (distanceKm >= ROUTE_THRESHOLD_KM) {
            String message = String.format(
                    "%s's average migration location shifted by about %.0f km between %d and %d.",
                    speciesName, distanceKm, earlierYear, laterYear);

            alerts.add(new MigrationAlert(speciesId, speciesName, AlertType.ROUTE_SHIFT, message, earlierYear, laterYear));
        }
    }

    /** Returns {averageLatitude, averageLongitude} for a list of records. */
    private double[] averageLocation(List<MigrationRecord> records) {
        double totalLat = 0;
        double totalLon = 0;
        for (MigrationRecord record : records) {
            totalLat += record.getLatitude();
            totalLon += record.getLongitude();
        }
        return new double[]{totalLat / records.size(), totalLon / records.size()};
    }

    /** Standard great-circle distance between two lat/long points, in kilometres. */
    private double haversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    // =====================================================================
    // Grouping
    // =====================================================================

    /** Groups records by the year of their parsed record date. Records with a bad/missing date are dropped. */
    private Map<Integer, List<MigrationRecord>> groupByYear(List<MigrationRecord> records) {
        // TreeMap keeps the years in order automatically, which is what analyze() needs.
        Map<Integer, List<MigrationRecord>> byYear = new TreeMap<>();

        for (MigrationRecord record : records) {
            LocalDate parsed = record.getParsedDate();
            if (parsed == null) {
                continue; // Malformed/missing date - can't attribute it to a year, so skip it.
            }
            int year = parsed.getYear();
            byYear.computeIfAbsent(year, k -> new ArrayList<>()).add(record);
        }
        return byYear;
    }

    /**
     * Adapts a verified sighting to the smaller migration-record shape that the
     * existing analyzer already understands: date plus latitude/longitude.
     */
    private MigrationRecord toMigrationRecord(Sighting sighting) {
        MigrationRecord record = new MigrationRecord();
        record.setSpeciesId(sighting.getSpeciesId());
        record.setLatitude(sighting.getLatitude());
        record.setLongitude(sighting.getLongitude());
        record.setRecordDate(sighting.getSightedAt());
        return record;
    }
}
