package com.sms.domain;

import java.util.Locale;

/**
 * Whitelisted sort columns for student directory queries.
 * Only these constant column names are ever placed in ORDER BY.
 */
public enum SortField {
    NAME("name"),
    EMAIL("email"),
    COURSE("course"),
    AGE("age"),
    CREATED_AT("created_at"),
    STUDENT_ID("student_id");

    private final String column;

    SortField(String column) {
        this.column = column;
    }

    public String getColumn() {
        return column;
    }

    public static SortField fromParam(String raw) {
        if (raw == null || raw.isBlank()) {
            return CREATED_AT;
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "name" -> NAME;
            case "email" -> EMAIL;
            case "course" -> COURSE;
            case "age" -> AGE;
            case "id", "student_id", "studentid" -> STUDENT_ID;
            case "created", "created_at", "createdat" -> CREATED_AT;
            default -> CREATED_AT;
        };
    }
}
