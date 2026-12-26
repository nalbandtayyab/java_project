package com.sms.dao;

import com.sms.model.Attendance;
import com.sms.model.AttendanceSummary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Plain JDBC implementation of AttendanceDao using PreparedStatement and try-with-resources.
 */
public class AttendanceDaoImpl implements AttendanceDao {

    private static final String UPSERT_SQL =
            "INSERT INTO attendance (student_id, subject, attendance_date, status, remarks) "
            + "VALUES (?, ?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks)";

    private static final String BASE_SELECT =
            "SELECT a.attendance_id, a.student_id, s.name AS student_name, s.course AS student_course, "
            + "a.subject, a.attendance_date, a.status, a.remarks "
            + "FROM attendance a JOIN students s ON s.student_id = a.student_id";

    private static final String FIND_BY_DATE_SUBJECT_SQL =
            BASE_SELECT + " WHERE a.attendance_date = ? AND a.subject = ?";

    private static final String SUMMARIZE_OVERALL_SQL =
            "SELECT COUNT(*) AS total, "
            + "COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) AS present_cnt, "
            + "COALESCE(SUM(CASE WHEN status = 'Late' THEN 1 ELSE 0 END), 0) AS late_cnt, "
            + "COALESCE(SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END), 0) AS absent_cnt "
            + "FROM attendance";

    private static final String SUMMARIZE_BY_STUDENT_SQL =
            SUMMARIZE_OVERALL_SQL + " WHERE student_id = ?";

    private static final String SUMMARIZE_BY_SUBJECT_STUDENT_SQL =
            "SELECT subject AS label, COUNT(*) AS total, "
            + "COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) AS present_cnt, "
            + "COALESCE(SUM(CASE WHEN status = 'Late' THEN 1 ELSE 0 END), 0) AS late_cnt, "
            + "COALESCE(SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END), 0) AS absent_cnt "
            + "FROM attendance WHERE student_id = ? GROUP BY subject ORDER BY subject ASC";

    private static final String SUMMARIZE_PER_STUDENT_SQL =
            "SELECT s.student_id, s.course, s.name AS label, COUNT(a.attendance_id) AS total, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END), 0) AS present_cnt, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Late' THEN 1 ELSE 0 END), 0) AS late_cnt, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END), 0) AS absent_cnt "
            + "FROM students s LEFT JOIN attendance a ON a.student_id = s.student_id "
            + "GROUP BY s.student_id, s.course, s.name ORDER BY s.course ASC, s.name ASC";

    private static final String SUMMARIZE_PER_STUDENT_COURSE_SQL =
            "SELECT s.student_id, s.course, s.name AS label, COUNT(a.attendance_id) AS total, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END), 0) AS present_cnt, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Late' THEN 1 ELSE 0 END), 0) AS late_cnt, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END), 0) AS absent_cnt "
            + "FROM students s LEFT JOIN attendance a ON a.student_id = s.student_id "
            + "WHERE s.course = ? "
            + "GROUP BY s.student_id, s.course, s.name ORDER BY s.course ASC, s.name ASC";

    private static final String SUMMARIZE_BY_COURSE_SQL =
            "SELECT s.course AS label, COUNT(a.attendance_id) AS total, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END), 0) AS present_cnt, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Late' THEN 1 ELSE 0 END), 0) AS late_cnt, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END), 0) AS absent_cnt "
            + "FROM students s LEFT JOIN attendance a ON a.student_id = s.student_id "
            + "GROUP BY s.course ORDER BY s.course ASC";

    private static final String DISTINCT_SUBJECTS_SQL =
            "SELECT DISTINCT subject FROM attendance ORDER BY subject ASC";

    private static final String DELETE_SQL =
            "DELETE FROM attendance WHERE attendance_id = ?";

    private final DataSource dataSource;

    public AttendanceDaoImpl(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    @Override
    public void upsertBatch(List<Attendance> entries) {
        if (entries == null || entries.isEmpty()) {
            return;
        }
        try (Connection conn = dataSource.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPSERT_SQL)) {
                for (Attendance entry : entries) {
                    ps.setInt(1, entry.getStudentId());
                    ps.setString(2, entry.getSubject());
                    ps.setDate(3, Date.valueOf(entry.getAttendanceDate()));
                    ps.setString(4, entry.getStatus());
                    ps.setString(5, entry.getRemarks());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DataAccessException("Failed to save attendance batch.", e);
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to acquire connection for attendance save.", e);
        }
    }

    @Override
    public List<Attendance> findFiltered(LocalDate date, String subject, String course, Integer studentId) {
        List<String> clauses = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        if (date != null) {
            clauses.add("a.attendance_date = ?");
            params.add(Date.valueOf(date));
        }
        if (subject != null && !subject.isBlank()) {
            clauses.add("a.subject = ?");
            params.add(subject.trim());
        }
        if (course != null && !course.isBlank()) {
            clauses.add("s.course = ?");
            params.add(course.trim());
        }
        if (studentId != null) {
            clauses.add("a.student_id = ?");
            params.add(studentId);
        }

        String where = clauses.isEmpty() ? "" : " WHERE " + String.join(" AND ", clauses);
        String sql = BASE_SELECT + where + " ORDER BY a.attendance_date DESC, a.subject ASC, s.name ASC";

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load attendance records.", e);
        }
    }

    @Override
    public Map<Integer, Attendance> findMapByDateAndSubject(LocalDate date, String subject) {
        Map<Integer, Attendance> map = new HashMap<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_DATE_SUBJECT_SQL)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, subject);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance row = mapRow(rs);
                    map.put(row.getStudentId(), row);
                }
            }
            return map;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load attendance map.", e);
        }
    }

    @Override
    public List<Attendance> findByStudent(int studentId, String subject) {
        return findFiltered(null, subject, null, studentId);
    }

    @Override
    public AttendanceSummary summarizeOverall() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUMMARIZE_OVERALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapSummary("Overall", rs) : new AttendanceSummary("Overall", 0, 0, 0, 0);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to summarize overall attendance.", e);
        }
    }

    @Override
    public AttendanceSummary summarizeByStudent(int studentId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUMMARIZE_BY_STUDENT_SQL)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSummary("Overall", rs) : new AttendanceSummary("Overall", 0, 0, 0, 0);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to summarize student attendance.", e);
        }
    }

    @Override
    public List<AttendanceSummary> summarizeBySubjectForStudent(int studentId) {
        List<AttendanceSummary> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUMMARIZE_BY_SUBJECT_STUDENT_SQL)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSummary(rs.getString("label"), rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to summarize attendance by subject.", e);
        }
    }

    @Override
    public List<AttendanceSummary> summarizePerStudent() {
        return summarizePerStudent(null);
    }

    @Override
    public List<AttendanceSummary> summarizePerStudent(String course) {
        boolean filterCourse = course != null && !course.isBlank();
        String sql = filterCourse ? SUMMARIZE_PER_STUDENT_COURSE_SQL : SUMMARIZE_PER_STUDENT_SQL;
        List<AttendanceSummary> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterCourse) {
                ps.setString(1, course.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AttendanceSummary(
                            rs.getInt("student_id"),
                            rs.getString("course"),
                            rs.getString("label"),
                            rs.getInt("total"),
                            rs.getInt("present_cnt"),
                            rs.getInt("late_cnt"),
                            rs.getInt("absent_cnt")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to summarize attendance per student.", e);
        }
    }

    @Override
    public List<AttendanceSummary> summarizeByCourse() {
        List<AttendanceSummary> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUMMARIZE_BY_COURSE_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapSummary(rs.getString("label"), rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to summarize attendance by course.", e);
        }
    }

    @Override
    public List<String> findDistinctSubjects() {
        List<String> subjects = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DISTINCT_SUBJECTS_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                subjects.add(rs.getString("subject"));
            }
            return subjects;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch distinct subjects.", e);
        }
    }

    @Override
    public boolean delete(int attendanceId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, attendanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete attendance id=" + attendanceId, e);
        }
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance row = new Attendance();
        row.setAttendanceId(rs.getInt("attendance_id"));
        row.setStudentId(rs.getInt("student_id"));
        row.setStudentName(rs.getString("student_name"));
        row.setStudentCourse(rs.getString("student_course"));
        row.setSubject(rs.getString("subject"));
        Date sqlDate = rs.getDate("attendance_date");
        if (sqlDate != null) {
            row.setAttendanceDate(sqlDate.toLocalDate());
        }
        row.setStatus(rs.getString("status"));
        row.setRemarks(rs.getString("remarks"));
        return row;
    }

    private AttendanceSummary mapSummary(String label, ResultSet rs) throws SQLException {
        return new AttendanceSummary(
                label,
                rs.getInt("total"),
                rs.getInt("present_cnt"),
                rs.getInt("late_cnt"),
                rs.getInt("absent_cnt")
        );
    }
}
