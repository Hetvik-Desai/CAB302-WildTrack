package com.wildtrack.service.pattern;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationRecord;

import java.util.List;
import java.util.Optional;

/**
 * One way of spotting a "notable change" between two consecutive years of a
 * species' migration records (US-R10).
 *
 * Each kind of change is its own class (Strategy pattern), so a new kind of
 * alert is added by writing a new detector, not by editing MigrationPatternAnalyzer.
 */
public interface PatternDetector {

    /**
     * Compares two consecutive years of records for one species.
     * The analyzer only calls this when both years have data and are directly
     * next to each other (e.g. 2023 -> 2024), so neither list is empty.
     *
     * @return an alert if this detector sees a notable change, otherwise empty
     */
    Optional<MigrationAlert> detect(int speciesId, String speciesName,
                                    int earlierYear, int laterYear,
                                    List<MigrationRecord> earlierRecords,
                                    List<MigrationRecord> laterRecords);
}
