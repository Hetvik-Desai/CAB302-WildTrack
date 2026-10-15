package com.wildtrack.service;

import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationRecord;
import java.util.ArrayList;
import java.util.List;


/**
 * Supplies migration data to the map screen.
 * Sits between the controllers and the DAO, the map does not
 * rely on where the data comes from
 */
public class MapService {
    private final MigrationRecordDAO dao;

    /**
     * Wires up the real SQLite-backed DAO, so controllers can just call
     * new MapService().
     */
    public MapService() {
        this.dao = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());
    }

    /**
     * Lets a dummy DAO get passed in so tests dont touch the real database.
     *
     * @param dao the data access object to read migration records from
     */

    public MapService(MigrationRecordDAO dao) {
        this.dao = dao;
    }

    /**
     * Builds a record list by first fetching every active species,
     * then pulling that species' migration records.
     *
     * @return every migration record across all active species
     */
    public List<MigrationRecord> getAllRecords() {
        List<MigrationRecord> list = new ArrayList<>();
        for (MigrationRecordDAO.SpeciesOption s : dao.findActiveSpeciesOptions()) {
            list.addAll(dao.findBySpeciesId(s.getSpeciesId()));
        }
        return list;
    }

    /**
     * Route for a single species by id.
     * @param speciesId the species to look up
     * @return that species' migration records
     */
    public List<MigrationRecord> getRouteForSpecies(int speciesId) {
        return dao.findBySpeciesId(speciesId);
    }

    /**
     * Species list for the dropdown on the map.
     * @return id and name pairs for every active species
     */
    public List<MigrationRecordDAO.SpeciesOption> getSpecies() {
        return dao.findActiveSpeciesOptions();
    }

    /**
     * Walks every species' records and collects each distinct region name,
     * then populates region filter
     * @return each region that appears in the data, with no duplicates
     */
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

    /**
     * Returns species that have at least one record in the region.
     * @param region the region name to match
     * @return species with at least one record in that region
     */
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