package com.sms.exception;

import java.util.List;

public class ValidationException extends RuntimeException {

    public record FieldErrorItem(String field, String message) {}

    private final List<FieldErrorItem> fieldErrors;

    public ValidationException(String message, List<FieldErrorItem> fieldErrors) {
        super(message);
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    public List<FieldErrorItem> getFieldErrors() {
        return fieldErrors;
    }
}
