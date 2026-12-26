package com.sms.exception;

/**
 * Thrown when a unique constraint violation (MySQL error 1062) occurs on a known field.
 */
public class DuplicateKeyException extends RuntimeException {

    private final String field;

    public DuplicateKeyException(String field, String message) {
        super(message);
        this.field = field;
    }

    public DuplicateKeyException(String field, String message, Throwable cause) {
        super(message, cause);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
