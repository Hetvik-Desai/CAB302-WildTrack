package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationRecord;
import java.util.ArrayList;
import java.util.List;

public class MapService {
    private final MigrationRecordDAO dao;

    // No-arg constructor used by the rest of the app: wires up the real
    // SQLite-backed DAO so controllers can just call `new MapService()`.

    public MapService() {
        this.dao = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());
    }

    // DI constructor used by tests: lets a fake/mock DAO be passed in so
    // tests don't touch the real database.
    public MapService(MigrationRecordDAO dao) {
        this.dao = dao;
    }

    // Builds the full record list by first fetching every active species, then
    // pulling that species migration records - there's no single
    // "get all records" DAO method, so this composes two calls.
    public List<MigrationRecord> getAllRecords() {
        List<MigrationRecord> list = new ArrayList<>();
        for (MigrationRecordDAO.SpeciesOption s : dao.findActiveSpeciesOptions()) {
            list.addAll(dao.findBySpeciesId(s.getSpeciesId()));
        }
        return list;
    }

    //Route for a single specie by id
    public List<MigrationRecord> getRouteForSpecies(int speciesId) {
        return dao.findBySpeciesId(speciesId);
    }

    //Species list for the dropdown in the map
    public List<MigrationRecordDAO.SpeciesOption> getSpecies() {
        return dao.findActiveSpeciesOptions();
    }

    // Walks every species records and collects each distinct region name,
    // used to populate the region filter dropdown on the map.
    public List<String> getRegions() {
        List<String> regions = new ArrayList<>();
        for (MigrationRecordDAO.SpeciesOption s : dao.findActiveSpeciesOptions()) {
            for (MigrationRecord r : dao.findBySpeciesId(s.getSpeciesId())) {
                if (r.getRegion() != null && !regions.contains(r.getRegion())) {
                    regions.add(r.getRegion());
                }
            }
        }
        return regions;
    }

    // Returns species that have at least one record in the given region.
    // `break` stops checking a species remaining records once one match is found,
    // since we only need to know it qualifies, not how many times.
    public List<MigrationRecordDAO.SpeciesOption> getSpeciesInRegion(String region) {
        List<MigrationRecordDAO.SpeciesOption> matches = new ArrayList<>();
        for (MigrationRecordDAO.SpeciesOption s : dao.findActiveSpeciesOptions()) {
            for (MigrationRecord r : dao.findBySpeciesId(s.getSpeciesId())) {
                if (region.equals(r.getRegion())) {
                    matches.add(s);
                    break;
                }
            }
        }
        return matches;
    }
}