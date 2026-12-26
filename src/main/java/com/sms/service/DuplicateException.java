package com.sms.service;

/**
 * Thrown when creating or updating a student violates a unique username or email rule.
 */
public class DuplicateException extends RuntimeException {

    private final String field;

    public DuplicateException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
