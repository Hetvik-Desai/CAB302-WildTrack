/*
package com.wildtrack.service.pattern;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationAlert.AlertType;
import com.wildtrack.model.MigrationRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

*/
/**
 * Flags a species whose first recorded sighting of the year moved a lot in the
 * calendar compared with the year before (US-R10).
 *//*

public class TimingShiftDetector implements PatternDetector {

    // If a species arrives this many days earlier/later than last year, that's "notable".
    private static final int TIMING_THRESHOLD_DAYS = 10;

    @Override
    public Optional<MigrationAlert> detect(int speciesId, String speciesName,
                                           int earlierYear, int laterYear,
                                           List<MigrationRecord> earlierRecords,
                                           List<MigrationRecord> laterRecords) {

        LocalDate earlierArrival = findEarliestDate(earlierRecords);
        LocalDate laterArrival = findEarliestDate(laterRecords);

        // If either year's dates couldn't be parsed, there's nothing reliable to compare.
        if (earlierArrival == null || laterArrival == null) {
            return Optional.empty();
        }

        int dayDifference = Math.abs(laterArrival.getDayOfYear() - earlierArrival.getDayOfYear());
        if (dayDifference < TIMING_THRESHOLD_DAYS) {
            return Optional.empty();
        }

        String direction = laterArrival.getDayOfYear() > earlierArrival.getDayOfYear() ? "later" : "earlier";
        String message = String.format(
                "%s's first recorded sighting in %d was %d days %s than in %d.",
                speciesName, laterYear, dayDifference, direction, earlierYear);

        return Optional.of(new MigrationAlert(speciesId, speciesName, AlertType.TIMING_SHIFT,
                message, earlierYear, laterYear));
    }

    */
/** Earliest (by parsed date) record in the list, or null if none of them have a usable date. *//*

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
}
*/
