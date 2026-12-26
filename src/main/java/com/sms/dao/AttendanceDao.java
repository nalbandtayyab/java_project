package com.sms.dao;

import com.sms.model.Attendance;
import com.sms.model.AttendanceSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Plain JDBC data access contract for subject-wise daily attendance.
 */
public interface AttendanceDao {

    void upsertBatch(List<Attendance> entries);

    List<Attendance> findFiltered(LocalDate date, String subject, String course, Integer studentId);

    Map<Integer, Attendance> findMapByDateAndSubject(LocalDate date, String subject);

    List<Attendance> findByStudent(int studentId, String subject);

    AttendanceSummary summarizeOverall();

    AttendanceSummary summarizeByStudent(int studentId);

    List<AttendanceSummary> summarizeBySubjectForStudent(int studentId);

    List<AttendanceSummary> summarizePerStudent();

    List<AttendanceSummary> summarizePerStudent(String course);

    List<AttendanceSummary> summarizeByCourse();

    List<String> findDistinctSubjects();

    boolean delete(int attendanceId);
}
