package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.EnvironmentalData;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqliteEnvironmentalDataDAO implements EnvironmentalDataDAO {

    private final ConnectionProvider connectionProvider;

    public SqliteEnvironmentalDataDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<EnvironmentalData> findByRegions(List<String> regions) {
        if (regions.isEmpty()) return new ArrayList<>();

        // Build "?, ?, ?" placeholders matching the number of regions
        String placeholders = String.join(",", regions.stream().map(r -> "?").toArray(String[]::new));
        String sql = "SELECT * FROM environmental_data WHERE region IN (" + placeholders + ")";

        List<EnvironmentalData> results = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < regions.size(); i++) {
                stmt.setString(i + 1, regions.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EnvironmentalData data = new EnvironmentalData();
                    data.setEnvironmentalDataId(rs.getInt("environmental_id"));
                    data.setRegion(rs.getString("region"));
                    data.setVariableType(rs.getString("variable_type"));
                    data.setValue(rs.getDouble("value"));
                    data.setUnit(rs.getString("unit"));
                    data.setRecordedDate(rs.getString("recorded_date"));
                    results.add(data);
                }
            }
            return results;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load environmental data for regions: " + regions, e);
        }
    }

}