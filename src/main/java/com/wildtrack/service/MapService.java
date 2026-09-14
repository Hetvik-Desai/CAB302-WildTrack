package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationRecord;
import java.util.ArrayList;
import java.util.List;

public class MapService {
    private final MigrationRecordDAO dao = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());

    //Retrieves all records, currently loops but Aditi can provide a findAll sql script and replace this to be efficient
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
}

