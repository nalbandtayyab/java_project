package com.sms.util;

/**
 * Thrown when a requested student record cannot be found.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
