package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationRecord;
import java.util.ArrayList;
import java.util.List;

public class MapService {
    private final MigrationRecordDAO dao = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());

    //Retrieves all records
    public List<MigrationRecord> getAllRecords() {
        List<MigrationRecord> list = new ArrayList<>();
        for (MigrationRecordDAO.SpeciesOption s : dao.findActiveSpeciesOptions()) {
            list.addAll(dao.findBySpeciesId(s.getSpeciesId()));
        }
        return list;
    }

    //Route for a single specie by id
    public List<MigrationRecord> getRouteForSpecies(int speciesId) {return dao.findBySpeciesId(speciesId);
    }

    //Species list for the dropdown in the map
    public List<MigrationRecordDAO.SpeciesOption> getSpecies() {return dao.findActiveSpeciesOptions();
    }

    //Unique regions across species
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

    //Retrieves species with at least 1 record in the selected region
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

