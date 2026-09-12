package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MapService {

    //TODO: replace with MigrationRecordDAO once DAO exists (owned by M4)
    private static final List<MigrationRecord> PLACEHOLDER = List.of(
            new MigrationRecord(1, 1, "Arctic",   71.0,  -8.0,  LocalDate.of(2026, 5, 10), 1, null),
            new MigrationRecord(2, 1, "Atlantic", 40.0, -30.0,  LocalDate.of(2026, 7, 2),  2, null),
            new MigrationRecord(3, 1, "Antarctic", -65.0, -60.0, LocalDate.of(2026, 12, 1), 3, null),
            new MigrationRecord(4, 2, "Tasman",   -42.88, 147.33, LocalDate.of(2026, 3, 12), 1, null),
            new MigrationRecord(5, 2, "Coral Sea", -18.0, 147.0, LocalDate.of(2026, 6, 20), 2, null)
    );

    public List<MigrationRecord> getAllRecords() {
        return PLACEHOLDER;
    }

    /** Returns the route of an animal by ID in order */
    public List<MigrationRecord> getRouteForSpecies(int speciesId) {
        return PLACEHOLDER.stream()
                .filter(r -> r.getSpeciesId() == speciesId)
                .sorted(Comparator.comparingInt(MigrationRecord::getSequenceOrder))
                .collect(Collectors.toList());
    }
}