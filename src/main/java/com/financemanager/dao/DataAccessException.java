package com.financemanager.dao;

/** Unchecked wrapper, so SQLException does not leak into the service and UI layers. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(Throwable cause) {
        super("Database operation failed", cause);
    }
}
