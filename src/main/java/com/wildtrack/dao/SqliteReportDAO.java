package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.Report;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite implementation of ReportDAO for the US-A09 reported-content workflow.
 *
 * As the DAO layer, this is the only class that writes raw SQL for the
 * {@code reports} table. It contains no business rules (for example, whether a
 * report may be resolved); those belong in AdminReportedContentService.
 *
 * All SQL uses PreparedStatement placeholders so values are never concatenated
 * into the query, which protects against SQL injection. Connections and
 * statements are opened in try-with-resources so they are always closed.
 */
public class SqliteReportDAO implements ReportDAO {

    /** Supplies database connections, so tests can swap in a different database. */
    private final ConnectionProvider connectionProvider;

    public SqliteReportDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    /**
     * Looks up a single report by its primary key.
     *
     * @param reportId the id of the report to find
     * @return the report, or an empty Optional if no report has that id
     * @throws DataAccessException if the database query fails
     */
    @Override
    public Optional<Report> findById(int reportId) {
        String sql = "SELECT report_id, sighting_id, reported_by_user_id, reason, status, "
                + "resolution_outcome, resolution_notes, created_at, resolved_at "
                + "FROM reports WHERE report_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reportId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRowToReport(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            // Wrap the checked SQLException so higher layers are not tied to JDBC.
            throw new DataAccessException("Failed to find report by id: " + reportId, e);
        }
    }

    /**
     * Returns every report, newest first. Filtering (for example open reports
     * only) is left to the service layer.
     *
     * @return all reports ordered by creation time, newest first
     * @throws DataAccessException if the database query fails
     */
    @Override
    public List<Report> findAll() {
        String sql = "SELECT report_id, sighting_id, reported_by_user_id, reason, status, "
                + "resolution_outcome, resolution_notes, created_at, resolved_at "
                + "FROM reports ORDER BY created_at DESC";

        List<Report> reports = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reports.add(mapRowToReport(rs));
            }
            return reports;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load reports", e);
        }
    }

    /**
     * Inserts a new report. report_id and created_at are not supplied here, so
     * the database is expected to generate them (auto-increment key and a
     * default timestamp in schema.sql).
     *
     * @param report the report to store
     * @throws DataAccessException if the insert fails
     */
    @Override
    public void insert(Report report) {
        String sql = "INSERT INTO reports (sighting_id, reported_by_user_id, reason, status, "
                + "resolution_outcome, resolution_notes, resolved_at) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindReportFields(stmt, report);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert report for sighting id: " + report.getSightingId(), e);
        }
    }

    /**
     * Updates every editable column of an existing report, identified by its id.
     * Used when an Admin resolves a report so the status, outcome, notes and
     * resolved time are saved together in one statement.
     *
     * @param report the report holding the new values
     * @throws DataAccessException if the update fails
     */
    @Override
    public void update(Report report) {
        String sql = "UPDATE reports SET sighting_id = ?, reported_by_user_id = ?, reason = ?, status = ?, "
                + "resolution_outcome = ?, resolution_notes = ?, resolved_at = ? WHERE report_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindReportFields(stmt, report);
            // Parameter 8 is the WHERE clause; parameters 1-7 are set by bindReportFields.
            stmt.setInt(8, report.getReportId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update report with id: " + report.getReportId(), e);
        }
    }

    /**
     * Binds the seven shared columns used by both INSERT and UPDATE, so the
     * parameter order is defined in one place and the two statements cannot
     * drift apart.
     *
     * The reporter id is nullable (a report may come from the system), and
     * setInt cannot accept null, so a null is written explicitly with setNull.
     */
    private void bindReportFields(PreparedStatement stmt, Report report) throws SQLException {
        stmt.setInt(1, report.getSightingId());
        if (report.getReportedByUserId() == null) {
            stmt.setNull(2, Types.INTEGER);
        } else {
            stmt.setInt(2, report.getReportedByUserId());
        }
        stmt.setString(3, report.getReason());
        stmt.setString(4, report.getStatus());
        stmt.setString(5, report.getResolutionOutcome());
        stmt.setString(6, report.getResolutionNotes());
        stmt.setString(7, report.getResolvedAt());
    }

    /**
     * Converts the current row of a ResultSet into a Report model object.
     *
     * rs.getInt returns 0 for SQL NULL, which would be indistinguishable from a
     * real user id of 0. getObject is checked for null first so a missing
     * reporter is kept as null rather than silently becoming 0.
     */
    private Report mapRowToReport(ResultSet rs) throws SQLException {
        Integer reportedByUserId = rs.getObject("reported_by_user_id") == null
                ? null
                : rs.getInt("reported_by_user_id");

        return new Report(
                rs.getInt("report_id"),
                rs.getInt("sighting_id"),
                reportedByUserId,
                rs.getString("reason"),
                rs.getString("status"),
                rs.getString("resolution_outcome"),
                rs.getString("resolution_notes"),
                rs.getString("created_at"),
                rs.getString("resolved_at")
        );
    }
}