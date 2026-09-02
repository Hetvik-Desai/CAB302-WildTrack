package com.wildtrack.dao;

/**
 * Wraps checked SQL errors so callers can handle database failures consistently
 * without depending directly on JDBC exception types.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
