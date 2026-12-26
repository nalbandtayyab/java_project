package com.sms.domain;

/**
 * Allowed attendance.status values matching chk_attendance_status in V5__attendance.sql.
 */
public enum AttendanceStatus {
    PRESENT("Present"),
    ABSENT("Absent"),
    LATE("Late");

    private final String label;

    AttendanceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AttendanceStatus fromLabel(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        for (AttendanceStatus status : values()) {
            if (status.label.equalsIgnoreCase(trimmed) || status.name().equalsIgnoreCase(trimmed)) {
                return status;
            }
        }
        return null;
    }
}
