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
 */
public class SqliteReportDAO implements ReportDAO {

    private final ConnectionProvider connectionProvider;

    public SqliteReportDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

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
            throw new DataAccessException("Failed to find report by id: " + reportId, e);
        }
    }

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

    @Override
    public void update(Report report) {
        String sql = "UPDATE reports SET sighting_id = ?, reported_by_user_id = ?, reason = ?, status = ?, "
                + "resolution_outcome = ?, resolution_notes = ?, resolved_at = ? WHERE report_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindReportFields(stmt, report);
            stmt.setInt(8, report.getReportId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update report with id: " + report.getReportId(), e);
        }
    }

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
