package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;
import java.util.List;
import java.util.stream.Collectors;

public class ResearchRecordFilter {

    /** Additional Filters by region and year. "All regions" or "All years" means no filtering on that field. */
    public static List<MigrationRecord> filter(List<MigrationRecord> records, String region, String year) {
        boolean anyRegion = region.equals("All regions");
        boolean anyYear = year.equals("All years");

        return records.stream()
                .filter(record -> anyRegion || record.getRegion().equalsIgnoreCase(region))
                .filter(record -> anyYear || (record.getParsedDate() != null
                        && String.valueOf(record.getParsedDate().getYear()).equals(year)))
                .collect(Collectors.toList());
    }
}
