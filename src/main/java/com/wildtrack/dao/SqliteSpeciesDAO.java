package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.Species;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite implementation of SpeciesDAO. Each method opens and closes its own
 * connection so resources are released even if a query fails.
 * findById() and findAll() only ever return active species - deactivated
 * ones are excluded at the SQL level (is_active = 1)
 */
public class SqliteSpeciesDAO implements SpeciesDAO {

    private final ConnectionProvider connectionProvider;

    public SqliteSpeciesDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<Species> findById(int id) {
        // AND is_active = 1: a deactivated species is treated as "not found"
        String sql = "SELECT species_id, common_name, scientific_name, description, "
                + "fun_facts, conservation_status, conservation_notes, is_active "
                + "FROM species WHERE species_id = ? AND is_active = 1";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRowToSpecies(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find species by id: " + id, e);
        }
    }

    @Override
    public List<Species> findAll() {
        // WHERE is_active = 1: only active species are returned. Admin screens that
        // need deactivated species too would need a separate
        // method - this one intentionally mirrors user-facing visibility.
        String sql = "SELECT species_id, common_name, scientific_name, description, "
                + "fun_facts, conservation_status, conservation_notes, is_active "
                + "FROM species WHERE is_active = 1 ORDER BY common_name";

        List<Species> speciesList = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                speciesList.add(mapRowToSpecies(rs));
            }
            return speciesList;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load all species", e);
        }
    }

    @Override
    public List<Species> findAllIncludingInactive() {
        // No is_active filter on purpose: the duplicate-name check must also see deactivated species
        String sql = "SELECT species_id, common_name, scientific_name, description, "
                + "fun_facts, conservation_status, conservation_notes, is_active "
                + "FROM species ORDER BY common_name";

        List<Species> speciesList = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                speciesList.add(mapRowToSpecies(rs));
            }
            return speciesList;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load all species including inactive", e);
        }
    }

    @Override
    public void insert(Species species) {
        String sql = "INSERT INTO species (common_name, scientific_name, description, "
                + "fun_facts, conservation_status, conservation_notes, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindSpeciesFields(stmt, species);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert species: " + species.getCommonName(), e);
        }
    }

    @Override
    public void update(Species species) {
        // executeUpdate() == 0 means speciesId didn't match any row
        String sql = "UPDATE species SET common_name = ?, scientific_name = ?, description = ?, "
                + "fun_facts = ?, conservation_status = ?, conservation_notes = ?, is_active = ? WHERE species_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindSpeciesFields(stmt, species);
            stmt.setInt(8, species.getSpeciesId());
            if (stmt.executeUpdate() == 0) {
                throw new DataAccessException("Species record no longer exists");
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update species with id: " + species.getSpeciesId(), e);
        }
    }

    @Override
    public void deactivate(int speciesId) {
        // AND is_active = 1 in the WHERE clause: guards against deactivating an already-inactive row
        String sql = "UPDATE species SET is_active = 0 WHERE species_id = ? AND is_active = 1";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, speciesId);
            if (stmt.executeUpdate() == 0) {
                throw new DataAccessException("Species record no longer exists or is already inactive");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to deactivate species with id: " + speciesId, e);
        }
    }

    // Shared column binding for insert() and update() - keeps parameter
    // order in sync between the two SQL statements. isActive() (boolean) is
    // stored as an INTEGER column, so it's converted to 1/0 here.
    private void bindSpeciesFields(PreparedStatement stmt, Species species) throws SQLException {
        stmt.setString(1, species.getCommonName());
        stmt.setString(2, species.getScientificName());
        stmt.setString(3, species.getDescription());
        stmt.setString(4, species.getFunFacts());
        stmt.setString(5, species.getConservationStatus());
        stmt.setString(6, species.getConservationNotes());
        stmt.setInt(7, species.isActive() ? 1 : 0);
    }

    // Converts one result row into a Species object. is_active is read back
    // as an int and converted to boolean via == 1
    private Species mapRowToSpecies(ResultSet rs) throws SQLException {
        Species species = new Species();
        species.setSpeciesId(rs.getInt("species_id"));
        species.setCommonName(rs.getString("common_name"));
        species.setScientificName(rs.getString("scientific_name"));
        species.setDescription(rs.getString("description"));
        species.setFunFacts(rs.getString("fun_facts"));
        species.setConservationStatus(rs.getString("conservation_status"));
        species.setConservationNotes(rs.getString("conservation_notes"));
        species.setActive(rs.getInt("is_active") == 1);
        return species;
    }
}
