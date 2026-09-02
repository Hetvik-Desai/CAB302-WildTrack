package com.wildtrack.database;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Supplies database connections to DAO classes. Keeping this as an interface
 * lets tests provide a temporary database instead of the normal application one.
 */
public interface ConnectionProvider {
    /** Opens a new JDBC connection for one database operation. */
    Connection getConnection() throws SQLException;
}
