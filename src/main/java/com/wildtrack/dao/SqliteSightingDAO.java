package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.Sighting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteSightingDAO implements SightingDAO {

    private final ConnectionProvider connectionProvider;

    public SqliteSightingDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<Sighting> findById(int id) {
        String sql = "SELECT sighting_id, user_id, species_id, latitude, longitude, "
                + "sighted_at, description, status "
                + "FROM sightings WHERE sighting_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRowToSighting(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find sighting by id: " + id, e);
        }
    }

    @Override
    public List<Sighting> findAll() {
        String sql = "SELECT sighting_id, user_id, species_id, latitude, longitude, "
                + "sighted_at, description, status "
                + "FROM sightings ORDER BY sighted_at DESC";

        List<Sighting> sightings = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                sightings.add(mapRowToSighting(rs));
            }
            return sightings;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load all sightings", e);
        }
    }

    @Override
    public List<Sighting> findByUserId(int userId) {
        String sql = "SELECT sighting_id, user_id, species_id, latitude, longitude, "
                + "sighted_at, description, status "
                + "FROM sightings WHERE user_id = ? ORDER BY sighted_at DESC";

        List<Sighting> sightings = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sightings.add(mapRowToSighting(rs));
                }
            }
            return sightings;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find sightings for user id: " + userId, e);
        }
    }

    @Override
    public void insert(Sighting sighting) {
        String sql = "INSERT INTO sightings (user_id, species_id, latitude, longitude, "
                + "sighted_at, description, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindSightingFields(stmt, sighting);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert sighting for species id: " + sighting.getSpeciesId(), e);
        }
    }

    @Override
    public void update(Sighting sighting) {
        String sql = "UPDATE sightings SET user_id = ?, species_id = ?, latitude = ?, longitude = ?, "
                + "sighted_at = ?, description = ?, status = ? WHERE sighting_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindSightingFields(stmt, sighting);
            stmt.setInt(8, sighting.getSightingId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update sighting with id: " + sighting.getSightingId(), e);
        }
    }

    @Override
    public void delete(int sightingId) {
        String sql = "DELETE FROM sightings WHERE sighting_id = ?";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sightingId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete sighting: " + sightingId, e);
        }
    }

    private void bindSightingFields(PreparedStatement stmt, Sighting sighting) throws SQLException {
        stmt.setInt(1, sighting.getUserId());
        stmt.setInt(2, sighting.getSpeciesId());
        stmt.setDouble(3, sighting.getLatitude());
        stmt.setDouble(4, sighting.getLongitude());
        stmt.setString(5, sighting.getSightedAt());
        stmt.setString(6, sighting.getDescription());
        stmt.setString(7, sighting.getStatus());
    }

    private Sighting mapRowToSighting(ResultSet rs) throws SQLException {
        Sighting sighting = new Sighting();
        sighting.setSightingId(rs.getInt("sighting_id"));
        sighting.setUserId(rs.getInt("user_id"));
        sighting.setSpeciesId(rs.getInt("species_id"));
        sighting.setLatitude(rs.getDouble("latitude"));
        sighting.setLongitude(rs.getDouble("longitude"));
        sighting.setSightedAt(rs.getString("sighted_at"));
        sighting.setDescription(rs.getString("description"));
        sighting.setStatus(rs.getString("status"));
        return sighting;
    }
}