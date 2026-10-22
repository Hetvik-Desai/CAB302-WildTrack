/*
package com.wildtrack.service.pattern;

import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationAlert.AlertType;
import com.wildtrack.model.MigrationRecord;

import java.util.List;
import java.util.Optional;

*/
/**
 * Flags a species whose average recorded location moved a long way compared
 * with the year before (US-R10).
 *//*

public class RouteShiftDetector implements PatternDetector {

    // If a species' average location moves more than this many km year-on-year, that's "notable".
    private static final double ROUTE_THRESHOLD_KM = 200.0;

    // Average radius of the Earth, used by the distance calculation below.
    private static final double EARTH_RADIUS_KM = 6371.0;

    @Override
    public Optional<MigrationAlert> detect(int speciesId, String speciesName,
                                           int earlierYear, int laterYear,
                                           List<MigrationRecord> earlierRecords,
                                           List<MigrationRecord> laterRecords) {

        double[] earlierCentre = averageLocation(earlierRecords);
        double[] laterCentre = averageLocation(laterRecords);

        double distanceKm = haversineDistanceKm(earlierCentre[0], earlierCentre[1], laterCentre[0], laterCentre[1]);
        if (distanceKm < ROUTE_THRESHOLD_KM) {
            return Optional.empty();
        }

        String message = String.format(
                "%s's average migration location shifted by about %.0f km between %d and %d.",
                speciesName, distanceKm, earlierYear, laterYear);

        return Optional.of(new MigrationAlert(speciesId, speciesName, AlertType.ROUTE_SHIFT,
                message, earlierYear, laterYear));
    }

    */
/** Returns {averageLatitude, averageLongitude} for a list of records. *//*

    private double[] averageLocation(List<MigrationRecord> records) {
        double totalLat = 0;
        double totalLon = 0;
        for (MigrationRecord record : records) {
            totalLat += record.getLatitude();
            totalLon += record.getLongitude();
        }
        return new double[]{totalLat / records.size(), totalLon / records.size()};
    }

    */
/** Standard great-circle distance between two lat/long points, in kilometres. *//*

    private double haversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }
}
*/
