package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Test helper: builds a fresh SQLite database in a temp folder from schema.sql,
 * so DAO tests never touch the real data/wildtrack.db file.
 */
public final class TestDatabase {

    private static final String SCHEMA_PATH = "/com/wildtrack/sql/schema.sql";

    private TestDatabase() { }

    /** Creates an empty database with the full WildTrack schema inside the given folder. */
    public static ConnectionProvider create(Path folder) {
        String url = "jdbc:sqlite:" + folder.resolve("test.db");
        ConnectionProvider provider = () -> {
            Connection connection = DriverManager.getConnection(url);
            // SQLite only enforces foreign keys if each connection turns them on
            try (Statement pragma = connection.createStatement()) {
                pragma.execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        };
        for (String sql : readSchemaStatements()) {
            execute(provider, sql);
        }
        return provider;
    }

    /** Runs one SQL statement, for setting up test data. */
    public static void execute(ConnectionProvider provider, String sql) {
        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Test database statement failed: " + sql, e);
        }
    }

    // Same approach as DatabaseConnection: drop full-line comments, split on ";"
    private static List<String> readSchemaStatements() {
        try (InputStream in = TestDatabase.class.getResourceAsStream(SCHEMA_PATH)) {
            if (in == null) {
                throw new IllegalStateException("Could not find schema.sql at " + SCHEMA_PATH);
            }
            StringBuilder script = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.trim().startsWith("--")) {
                        script.append(line).append("\n");
                    }
                }
            }
            List<String> statements = new ArrayList<>();
            for (String raw : script.toString().split(";")) {
                if (!raw.trim().isEmpty()) {
                    statements.add(raw.trim());
                }
            }
            return statements;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read schema.sql", e);
        }
    }
}
