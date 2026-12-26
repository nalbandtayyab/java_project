package com.sms.domain;

/**
 * Application roles stored in HttpSession and audit_logs.
 */
public enum Role {
    ADMIN("admin"),
    STUDENT("student");

    private final String value;

    Role(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Role fromValue(String raw) {
        if (raw == null) {
            return null;
        }
        for (Role role : values()) {
            if (role.value.equalsIgnoreCase(raw.trim())) {
                return role;
            }
        }
        return null;
    }
}
