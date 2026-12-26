package com.sms.model;

/**
 * Aggregated attendance counts for a student, subject, or overall view.
 */
public class AttendanceSummary {

    private Integer studentId;
    private String course;
    private String label;
    private int total;
    private int present;
    private int late;
    private int absent;

    public AttendanceSummary() {
    }

    public AttendanceSummary(String label, int total, int present, int late, int absent) {
        this.label = label;
        this.total = total;
        this.present = present;
        this.late = late;
        this.absent = absent;
    }

    public AttendanceSummary(Integer studentId, String course, String label,
                             int total, int present, int late, int absent) {
        this.studentId = studentId;
        this.course = course;
        this.label = label;
        this.total = total;
        this.present = present;
        this.late = late;
        this.absent = absent;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getPresent() {
        return present;
    }

    public void setPresent(int present) {
        this.present = present;
    }

    public int getLate() {
        return late;
    }

    public void setLate(int late) {
        this.late = late;
    }

    public int getAbsent() {
        return absent;
    }

    public void setAbsent(int absent) {
        this.absent = absent;
    }

    /** Counts Present and Late as attended, rounded to one decimal place. */
    public double getPercentage() {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round(((present + late) * 1000.0) / total) / 10.0;
    }
}
