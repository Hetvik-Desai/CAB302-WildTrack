package com.wildtrack.service;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Sighting;
import com.wildtrack.service.pattern.PatternDetector;
import com.wildtrack.service.pattern.RouteShiftDetector;
import com.wildtrack.service.pattern.TimingShiftDetector;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Looks at one species' migration history and works out if anything "notable" changed
 * from one year to the next (US-R10, US-R11).
 *
 * This class only decides WHICH years are compared. It only compares two years if BOTH
 * years actually have migration records - a year with no data is just skipped, never
 * treated as "the species didn't move" (US-S04 / US-R10 AC).
 *
 * WHAT counts as notable is decided by the PatternDetectors it is given (Strategy pattern).
 * The thresholds live inside each detector - they're a simple, defined rule the whole team
 * can see and tweak, not a perfect scientific model.
 */
public class MigrationPatternAnalyzer {

    private final List<PatternDetector> detectors;

    /** Default setup used by the app: look for timing shifts, then route shifts. */
    public MigrationPatternAnalyzer() {
        this(List.of(new TimingShiftDetector(), new RouteShiftDetector()));
    }

    /** Lets a caller (or a test) choose exactly which detectors run, in the order given. */
    public MigrationPatternAnalyzer(List<PatternDetector> detectors) {
        this.detectors = List.copyOf(detectors);
    }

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

            for (PatternDetector detector : detectors) {
                detector.detect(speciesId, speciesName, earlierYear, laterYear, earlierRecords, laterRecords)
                        .ifPresent(alerts::add);
            }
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
