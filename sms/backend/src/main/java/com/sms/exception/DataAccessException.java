package com.sms.exception;

/**
 * Unchecked wrapper for JDBC SQLExceptions so services and controllers stay SQL-agnostic.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
