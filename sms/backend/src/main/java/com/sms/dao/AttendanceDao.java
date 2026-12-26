package com.sms.dao;

import com.sms.domain.AttendanceRecord;
import com.sms.domain.AttendanceSummary;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

/**
 * Plain JDBC data access contract for attendance.
 */
public interface AttendanceDao {

    void upsertBatch(Connection conn, List<AttendanceRecord> records);

    List<AttendanceRecord> findFiltered(LocalDate date, String subject, String course, Integer studentId);

    AttendanceSummary summarizeOverall();

    AttendanceSummary summarizeByStudent(int studentId);

    List<AttendanceSummary> summarizeBySubjectForStudent(int studentId);

    List<AttendanceSummary> summarizePerStudent();

    List<AttendanceSummary> summarizePerStudent(String course);

    List<AttendanceSummary> summarizeByCourse();

    List<String> distinctSubjects();

    boolean delete(Connection conn, int attendanceId);
}
