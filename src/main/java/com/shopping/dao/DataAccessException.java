package com.shopping.dao;

/**
 * Wraps low-level SQLExceptions into a clean application-level data access exception.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
