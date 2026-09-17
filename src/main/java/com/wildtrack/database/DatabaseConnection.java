package com.wildtrack.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton responsible for opening the local SQLite database and creating its
 * schema when the application is first set up.
 */
public final class DatabaseConnection implements ConnectionProvider {
    // =====================================================================
    // Configuration
    // =====================================================================

    // The path is relative to the project/application working directory.
    private static final String DB_URL = "jdbc:sqlite:data/wildtrack.db";
    private static final String SCHEMA_RESOURCE_PATH = "/com/wildtrack/sql/schema.sql";

    private static DatabaseConnection instance;

    static {
        // Load the driver once so a configuration problem is reported early.
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("SQLite JDBC driver not found on classpath. "
                    + "Check pom.xml has org.xerial:sqlite-jdbc.", e);
        }
    }
    private DatabaseConnection() {
    }

    /** Returns the single shared connection factory used by the application. */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    // =====================================================================
    // Public API - Connection Access
    // =====================================================================

    @Override
    public Connection getConnection() throws SQLException {
        ensureDataDirectoryExists();

        Connection connection = DriverManager.getConnection(DB_URL);
        // SQLite does not enforce foreign keys unless each connection enables them.
        try (Statement pragma = connection.createStatement()) {
            pragma.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    // =====================================================================
    // Public API - Schema Bootstrapping
    // =====================================================================

    /** Creates the tables and indexes declared in schema.sql if they do not exist. */
    public void initializeSchema() {
        String schemaScript = readSchemaResource();

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {


            // The schema contains simple statements, so splitting on semicolons is sufficient here.
            for (String rawStatement : schemaScript.split(";")) {
                String sql = rawStatement.trim();
                if (!sql.isEmpty()) {
                    statement.executeUpdate(sql);
                }
            }
            System.out.println("Database schema initialized (or already up to date).");

        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database schema", e);
        }
    }
    // =====================================================================
    // Private Helpers
    // =====================================================================

    /** Ensures SQLite has a folder in which it can create the database file. */
    private void ensureDataDirectoryExists() throws SQLException {
        Path dataDir = Paths.get("data");
        if (!Files.exists(dataDir)) {
            try {
                Files.createDirectories(dataDir);
            } catch (IOException e) {
                throw new SQLException("Could not create data/ directory for the database", e);
            }
        }
    }

    /** Reads schema.sql off the classpath and strips full-line comments before returning it. */
    private String readSchemaResource() {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(SCHEMA_RESOURCE_PATH)) {
            if (in == null) {
                throw new IllegalStateException("Could not find schema.sql on classpath at "
                        + SCHEMA_RESOURCE_PATH + ". Check it's under resources/com/wildtrack/sql/");
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // Strip full-line comments so they do not confuse the ";" split above.
                    if (!line.trim().startsWith("--")) {
                        sb.append(line).append("\n");
                    }
                }
            }
            return sb.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read schema.sql", e);
        }
    }
}
