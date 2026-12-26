package com.sms.service;

import com.sms.dao.AttendanceDao;
import com.sms.model.Attendance;
import com.sms.model.AttendanceSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Business logic for subject-wise daily attendance marking and reporting.
 */
public class AttendanceService {

    public static final Set<String> ALLOWED_STATUSES = Set.of("Present", "Absent", "Late");

    private final AttendanceDao attendanceDao;

    public AttendanceService(AttendanceDao attendanceDao) {
        this.attendanceDao = Objects.requireNonNull(attendanceDao, "attendanceDao must not be null");
    }

    public void saveBatch(LocalDate date, String subject, List<Attendance> entries) {
        if (date == null) {
            throw new IllegalArgumentException("Attendance date is required.");
        }
        if (subject == null || subject.isBlank() || subject.trim().length() > 100) {
            throw new IllegalArgumentException("Subject is required (max 100 characters).");
        }
        String cleanSubject = subject.trim();
        for (Attendance entry : entries) {
            if (!ALLOWED_STATUSES.contains(entry.getStatus())) {
                throw new IllegalArgumentException("Invalid attendance status: " + entry.getStatus());
            }
            entry.setAttendanceDate(date);
            entry.setSubject(cleanSubject);
            if (entry.getRemarks() != null) {
                String cleanRemarks = entry.getRemarks().trim();
                entry.setRemarks(cleanRemarks.isEmpty() ? null :
                        (cleanRemarks.length() > 255 ? cleanRemarks.substring(0, 255) : cleanRemarks));
            }
        }
        attendanceDao.upsertBatch(entries);
    }

    public List<Attendance> findFiltered(LocalDate date, String subject, String course, Integer studentId) {
        return attendanceDao.findFiltered(date, subject, course, studentId);
    }

    public Map<Integer, Attendance> findMapByDateAndSubject(LocalDate date, String subject) {
        return attendanceDao.findMapByDateAndSubject(date, subject.trim());
    }

    public List<Attendance> findForStudent(int studentId, String subject) {
        return attendanceDao.findByStudent(studentId, subject);
    }

    public AttendanceSummary getOverallSummary() {
        return attendanceDao.summarizeOverall();
    }

    public AttendanceSummary getStudentSummary(int studentId) {
        return attendanceDao.summarizeByStudent(studentId);
    }

    public List<AttendanceSummary> getSubjectBreakdownForStudent(int studentId) {
        return attendanceDao.summarizeBySubjectForStudent(studentId);
    }

    public List<AttendanceSummary> getPerStudentSummary() {
        return attendanceDao.summarizePerStudent();
    }

    public List<AttendanceSummary> getPerStudentSummary(String course) {
        return attendanceDao.summarizePerStudent(course);
    }

    public List<AttendanceSummary> getByCourseSummary() {
        return attendanceDao.summarizeByCourse();
    }

    public List<String> getDistinctSubjects() {
        return attendanceDao.findDistinctSubjects();
    }

    public boolean delete(int attendanceId) {
        return attendanceDao.delete(attendanceId);
    }
}
