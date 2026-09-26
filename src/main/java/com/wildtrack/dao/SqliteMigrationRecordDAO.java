package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.MigrationRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * SQLite implementation. Each method opens and closes its own connection so resources are released even if a query fails.
 */
public class SqliteMigrationRecordDAO implements MigrationRecordDAO {
    // =====================================================================
    // Fields
    // =====================================================================

    private final ConnectionProvider connectionProvider;

    // =====================================================================
    // Constructors
    // =====================================================================

    public SqliteMigrationRecordDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    // =====================================================================
    // Public API - Reads
    // =====================================================================

    @Override
    public List<MigrationRecord> findBySpeciesId(int speciesId) {
        // No ORDER BY here on purpose: record_date is stored as dd-MM-yyyy
        // text, so a SQL string sort would put "05-10-2023" before
        // "15-06-2023"
        String sql = "SELECT * FROM migration_records WHERE species_id = ?";
        List<MigrationRecord> records = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, speciesId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRowToRecord(rs));
                }
            }

            records.sort(
                    Comparator.comparing(MigrationRecord::getParsedDate,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(r -> r.getSequenceOrder() == null ? 0 : r.getSequenceOrder())
            );
            return records;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load migration records for species id: " + speciesId, e);
        }
    }

    @Override
    public List<MigrationRecord> findAll() {
        String sql = "SELECT * FROM migration_records ORDER BY migration_id";
        List<MigrationRecord> records = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) records.add(mapRowToRecord(rs));
            return records;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load migration records", e);
        }
    }

    @Override
    public void insert(MigrationRecord record) {
        String sql = "INSERT INTO migration_records (species_id, region, latitude, longitude, record_date, sequence_order, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            bindRecord(stmt, record);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add migration record", e);
        }
    }

    @Override
    // If executeUpdate() reports 0 rows changed, the migrationId didn't
    // match any row: most likely it was deleted
    public void update(MigrationRecord record) {
        String sql = "UPDATE migration_records SET species_id = ?, region = ?, latitude = ?, longitude = ?, record_date = ?, sequence_order = ?, notes = ? WHERE migration_id = ?";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            bindRecord(stmt, record);
            stmt.setInt(8, record.getMigrationId());
            if (stmt.executeUpdate() == 0) throw new DataAccessException("Migration record no longer exists");
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update migration record", e);
        }
    }

    @Override
    public void delete(int migrationId) {
        // "0 rows affected" check as update()
        String sql = "DELETE FROM migration_records WHERE migration_id = ?";
        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, migrationId);
            if (stmt.executeUpdate() == 0) throw new DataAccessException("Migration record no longer exists");
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete migration record", e);
        }
    }

    // Shared column binding for insert() and update() - keeps parameter order in sync between the two SQL statements.
    // sequence_order is nullable in the schema, so it needs explicit setNull()
    private void bindRecord(PreparedStatement stmt, MigrationRecord record) throws SQLException {
        stmt.setInt(1, record.getSpeciesId());
        stmt.setString(2, record.getRegion());
        stmt.setDouble(3, record.getLatitude());
        stmt.setDouble(4, record.getLongitude());
        stmt.setString(5, record.getRecordDate());
        if (record.getSequenceOrder() == null) stmt.setNull(6, java.sql.Types.INTEGER);
        else stmt.setInt(6, record.getSequenceOrder());
        stmt.setString(7, record.getNotes());
    }

    @Override
    public List<SpeciesOption> findActiveSpeciesOptions() {
        // is_active = 1 is what makes this "active only"
        String sql = "SELECT species_id, common_name FROM species WHERE is_active = 1 ORDER BY common_name";
        List<SpeciesOption> options = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                options.add(new SpeciesOption(rs.getInt("species_id"), rs.getString("common_name")));
            }
            return options;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load active species list", e);
        }
    }

    // =====================================================================
    // Private Helpers
    // =====================================================================

    // Converts one result row into a MigrationRecord. sequence_order needs rs.wasNull() after getInt()
    // because getInt() returns 0 for SQL NULL
    private MigrationRecord mapRowToRecord(ResultSet rs) throws SQLException {
        MigrationRecord record = new MigrationRecord();
        record.setMigrationId(rs.getInt("migration_id"));
        record.setSpeciesId(rs.getInt("species_id"));
        record.setRegion(rs.getString("region"));
        record.setLatitude(rs.getDouble("latitude"));
        record.setLongitude(rs.getDouble("longitude"));
        record.setRecordDate(rs.getString("record_date"));

        int sequenceOrder = rs.getInt("sequence_order");
        record.setSequenceOrder(rs.wasNull() ? null : sequenceOrder);

        record.setNotes(rs.getString("notes"));
        record.setCreatedAt(rs.getString("created_at"));
        return record;
    }
}
