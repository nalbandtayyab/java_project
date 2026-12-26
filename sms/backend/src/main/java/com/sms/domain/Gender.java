package com.sms.domain;

/**
 * Allowed student gender values matching chk_students_gender in V1__schema.sql.
 */
public enum Gender {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Gender fromLabel(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        for (Gender gender : values()) {
            if (gender.label.equalsIgnoreCase(trimmed) || gender.name().equalsIgnoreCase(trimmed)) {
                return gender;
            }
        }
        return null;
    }
}
