package com.sms.dao;

import com.sms.domain.Gender;
import com.sms.domain.PageRequest;
import com.sms.domain.Student;
import com.sms.exception.DataAccessException;
import com.sms.exception.DuplicateKeyException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Plain JDBC implementation of StudentDao using PreparedStatement and try-with-resources.
 * Uses OffsetDateTime (UTC) consistently for all timestamps.
 */
public class StudentDaoImpl implements StudentDao {

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    private static final String SELECT_COLUMNS =
            "student_id, name, age, gender, email, mobile, course, address, username, "
            + "password_hash, created_at, updated_at";

    private static final String FIND_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students WHERE student_id = ?";

    private static final String FIND_BY_USERNAME_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students WHERE username = ?";

    private static final String EXISTS_BY_USERNAME_SQL =
            "SELECT 1 FROM students WHERE username = ? LIMIT 1";

    private static final String EXISTS_BY_USERNAME_EXCLUDING_SQL =
            "SELECT 1 FROM students WHERE username = ? AND student_id <> ? LIMIT 1";

    private static final String EXISTS_BY_EMAIL_SQL =
            "SELECT 1 FROM students WHERE email = ? LIMIT 1";

    private static final String EXISTS_BY_EMAIL_EXCLUDING_SQL =
            "SELECT 1 FROM students WHERE email = ? AND student_id <> ? LIMIT 1";

    private static final String INSERT_SQL =
            "INSERT INTO students (name, age, gender, email, mobile, course, address, username, password_hash) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_WITHOUT_PASSWORD_SQL =
            "UPDATE students SET name = ?, age = ?, gender = ?, email = ?, mobile = ?, "
            + "course = ?, address = ?, username = ? WHERE student_id = ?";

    private static final String UPDATE_WITH_PASSWORD_SQL =
            "UPDATE students SET name = ?, age = ?, gender = ?, email = ?, mobile = ?, "
            + "course = ?, address = ?, username = ?, password_hash = ? WHERE student_id = ?";

    private static final String UPDATE_CONTACT_SQL =
            "UPDATE students SET mobile = ?, address = ? WHERE student_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM students WHERE student_id = ?";

    private static final String COUNT_ALL_SQL =
            "SELECT COUNT(*) FROM students";

    private static final String COUNT_BY_COURSE_SQL =
            "SELECT course, COUNT(*) AS cnt FROM students GROUP BY course ORDER BY cnt DESC, course ASC";

    private static final String COUNT_BY_GENDER_SQL =
            "SELECT gender, COUNT(*) AS cnt FROM students GROUP BY gender ORDER BY cnt DESC, gender ASC";

    private static final String FIND_RECENT_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students ORDER BY created_at DESC, student_id DESC LIMIT ?";

    private static final String DISTINCT_COURSES_SQL =
            "SELECT DISTINCT course FROM students ORDER BY course ASC";

    private static final String LATEST_CREATED_AT_SQL =
            "SELECT MAX(created_at) FROM students";

    private final DataSource dataSource;

    public StudentDaoImpl(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    @Override
    public Optional<Student> findById(int studentId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID_SQL)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch student id=" + studentId, e);
        }
    }

    @Override
    public Optional<Student> findByUsername(String username) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USERNAME_SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch student by username.", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return exists(EXISTS_BY_USERNAME_SQL, username, null, "username");
    }

    @Override
    public boolean existsByUsername(String username, int excludeId) {
        return exists(EXISTS_BY_USERNAME_EXCLUDING_SQL, username, excludeId, "username");
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists(EXISTS_BY_EMAIL_SQL, email, null, "email");
    }

    @Override
    public boolean existsByEmail(String email, int excludeId) {
        return exists(EXISTS_BY_EMAIL_EXCLUDING_SQL, email, excludeId, "email");
    }

    @Override
    public List<Student> search(PageRequest request) {
        List<Object> params = new ArrayList<>();
        String whereClause = buildFilterWhere(request.getQ(), request.getCourse(), params);

        // Sort column and direction come strictly from whitelisted enums, never from raw input.
        String sql = "SELECT " + SELECT_COLUMNS + " FROM students" + whereClause
                + " ORDER BY " + request.getSort().getColumn() + " " + request.getDir().getSql()
                + ", student_id ASC LIMIT ? OFFSET ?";

        List<Student> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = bindParams(ps, params);
            ps.setInt(idx++, request.getSize());
            ps.setInt(idx, request.getOffset());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search students.", e);
        }
    }

    @Override
    public int count(String q, String course) {
        List<Object> params = new ArrayList<>();
        String whereClause = buildFilterWhere(q, course, params);
        String sql = "SELECT COUNT(*) FROM students" + whereClause;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count filtered students.", e);
        }
    }

    @Override
    public int insert(Student student) {
        try (Connection conn = dataSource.getConnection()) {
            return insert(conn, student);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to open connection for student insert.", e);
        }
    }

    @Override
    public int insert(Connection conn, Student student) {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender().getLabel());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getMobile());
            ps.setString(6, student.getCourse());
            ps.setString(7, student.getAddress());
            ps.setString(8, student.getUsername());
            ps.setString(9, student.getPasswordHash());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new DataAccessException("Student insert affected 0 rows.", null);
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    student.setStudentId(id);
                    return id;
                }
                throw new DataAccessException("Student insert did not return a generated ID.", null);
            }
        } catch (SQLException e) {
            throw translateSqlException("Failed to insert student.", e);
        }
    }

    @Override
    public boolean update(Student student) {
        try (Connection conn = dataSource.getConnection()) {
            return update(conn, student);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to open connection for student update.", e);
        }
    }

    @Override
    public boolean update(Connection conn, Student student) {
        boolean updatePassword = student.getPasswordHash() != null && !student.getPasswordHash().isBlank();
        String sql = updatePassword ? UPDATE_WITH_PASSWORD_SQL : UPDATE_WITHOUT_PASSWORD_SQL;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender().getLabel());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getMobile());
            ps.setString(6, student.getCourse());
            ps.setString(7, student.getAddress());
            ps.setString(8, student.getUsername());
            if (updatePassword) {
                ps.setString(9, student.getPasswordHash());
                ps.setInt(10, student.getStudentId());
            } else {
                ps.setInt(9, student.getStudentId());
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw translateSqlException("Failed to update student id=" + student.getStudentId(), e);
        }
    }

    @Override
    public boolean updateContact(int studentId, String mobile, String address) {
        try (Connection conn = dataSource.getConnection()) {
            return updateContact(conn, studentId, mobile, address);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to open connection for contact update.", e);
        }
    }

    @Override
    public boolean updateContact(Connection conn, int studentId, String mobile, String address) {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_CONTACT_SQL)) {
            ps.setString(1, mobile);
            ps.setString(2, address);
            ps.setInt(3, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update contact for student id=" + studentId, e);
        }
    }

    @Override
    public boolean delete(int studentId) {
        try (Connection conn = dataSource.getConnection()) {
            return delete(conn, studentId);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to open connection for student delete.", e);
        }
    }

    @Override
    public boolean delete(Connection conn, int studentId) {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete student id=" + studentId, e);
        }
    }

    @Override
    public int countAll() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count all students.", e);
        }
    }

    @Override
    public Map<String, Integer> countByCourse() {
        return queryGroupCounts(COUNT_BY_COURSE_SQL, "course");
    }

    @Override
    public Map<String, Integer> countByGender() {
        return queryGroupCounts(COUNT_BY_GENDER_SQL, "gender");
    }

    @Override
    public List<Student> findRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<Student> students = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_RECENT_SQL)) {
            ps.setInt(1, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
            return students;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch recent students.", e);
        }
    }

    @Override
    public List<String> distinctCourses() {
        List<String> courses = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DISTINCT_COURSES_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(rs.getString("course"));
            }
            return courses;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch distinct courses.", e);
        }
    }

    @Override
    public Optional<OffsetDateTime> latestCreatedAt() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(LATEST_CREATED_AT_SQL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Timestamp ts = rs.getTimestamp(1);
                if (ts != null) {
                    return Optional.of(ts.toInstant().atOffset(ZoneOffset.UTC));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch latest registration timestamp.", e);
        }
    }

    private boolean exists(String sql, String value, Integer excludeId, String fieldName) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check uniqueness for " + fieldName, e);
        }
    }

    private Map<String, Integer> queryGroupCounts(String sql, String labelColumn) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString(labelColumn), rs.getInt("cnt"));
            }
            return counts;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to group counts by " + labelColumn, e);
        }
    }

    private String buildFilterWhere(String q, String course, List<Object> params) {
        List<String> clauses = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            // Escape LIKE wildcards so literal %, _, and \ match as ordinary characters.
            String escaped = escapeLike(q.trim().toLowerCase(Locale.ROOT));
            String pattern = "%" + escaped + "%";
            clauses.add("(LOWER(name) LIKE ? ESCAPE '\\\\'"
                    + " OR LOWER(email) LIKE ? ESCAPE '\\\\'"
                    + " OR LOWER(course) LIKE ? ESCAPE '\\\\'"
                    + " OR LOWER(username) LIKE ? ESCAPE '\\\\')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (course != null && !course.isBlank()) {
            clauses.add("course = ?");
            params.add(course.trim());
        }
        return clauses.isEmpty() ? "" : " WHERE " + String.join(" AND ", clauses);
    }

    private String escapeLike(String raw) {
        return raw.replace("\\", "\\\\")
                  .replace("%", "\\%")
                  .replace("_", "\\_");
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        return idx;
    }

    private RuntimeException translateSqlException(String context, SQLException e) {
        if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
            String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
            if (msg.contains("uq_students_email") || msg.contains("email")) {
                return new DuplicateKeyException("email", "Email already registered.", e);
            }
            if (msg.contains("uq_students_username") || msg.contains("username")) {
                return new DuplicateKeyException("username", "Username already taken.", e);
            }
            return new DuplicateKeyException("username", "Username or email already exists.", e);
        }
        return new DataAccessException(context, e);
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getInt("student_id"));
        student.setName(rs.getString("name"));
        student.setAge(rs.getInt("age"));
        student.setGender(Gender.fromLabel(rs.getString("gender")));
        student.setEmail(rs.getString("email"));
        student.setMobile(rs.getString("mobile"));
        student.setCourse(rs.getString("course"));
        student.setAddress(rs.getString("address"));
        student.setUsername(rs.getString("username"));
        student.setPasswordHash(rs.getString("password_hash"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            student.setCreatedAt(created.toInstant().atOffset(ZoneOffset.UTC));
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            student.setUpdatedAt(updated.toInstant().atOffset(ZoneOffset.UTC));
        }
        return student;
    }
}
