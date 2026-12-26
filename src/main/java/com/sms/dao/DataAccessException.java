package com.sms.dao;

/**
 * Unchecked wrapper for JDBC SQLExceptions so service and web layers
 * stay decoupled from checked SQL exceptions.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
