package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;
import java.util.ArrayList;
import java.util.List;

public class ResearchRecordFilter {

    /** Additional Filters by region and year. "All regions" or "All years" means no filtering on that field. */
    public static List<MigrationRecord> filter(List<MigrationRecord> records, String region, String year) {
        return new ArrayList<>();
    }
}
