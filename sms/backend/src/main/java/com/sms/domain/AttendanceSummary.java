package com.sms.domain;

/**
 * Aggregated counts for attendance summaries.
 * Attendance percentage counts Present and Late as attended.
 */
public record AttendanceSummary(
        Integer studentId,
        String course,
        String label,
        int total,
        int present,
        int late,
        int absent
) {
    public AttendanceSummary(String label, int total, int present, int late, int absent) {
        this(null, null, label, total, present, late, absent);
    }

    public double percentage() {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round(((present + late) * 1000.0) / total) / 10.0;
    }
}
