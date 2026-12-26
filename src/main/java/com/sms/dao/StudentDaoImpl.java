package com.sms.dao;

import com.sms.model.Student;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Plain JDBC implementation of StudentDao using PreparedStatement and try-with-resources.
 */
public class StudentDaoImpl implements StudentDao {

    private static final String SELECT_COLUMNS =
            "student_id, name, age, gender, email, mobile, course, address, username, password_hash, created_at";

    private static final String FIND_ALL_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students ORDER BY student_id ASC";

    private static final String FIND_BY_ID_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students WHERE student_id = ?";

    private static final String FIND_BY_USERNAME_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students WHERE username = ?";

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

    private static final String EXISTS_BY_USERNAME_SQL =
            "SELECT 1 FROM students WHERE username = ? LIMIT 1";

    private static final String EXISTS_BY_EMAIL_SQL =
            "SELECT 1 FROM students WHERE email = ? LIMIT 1";

    private static final String COUNT_BY_COURSE_SQL =
            "SELECT course, COUNT(*) AS cnt FROM students GROUP BY course ORDER BY cnt DESC, course ASC";

    private static final String COUNT_BY_GENDER_SQL =
            "SELECT gender, COUNT(*) AS cnt FROM students GROUP BY gender ORDER BY cnt DESC, gender ASC";

    private static final String FIND_RECENT_SQL =
            "SELECT " + SELECT_COLUMNS + " FROM students ORDER BY created_at DESC, student_id DESC LIMIT ?";

    private final DataSource dataSource;

    public StudentDaoImpl(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    @Override
    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch all students.", e);
        }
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
            throw new DataAccessException("Failed to fetch student by id: " + studentId, e);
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
            throw new DataAccessException("Failed to fetch student by username: " + username, e);
        }
    }

    @Override
    public int insert(Student student) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getMobile());
            ps.setString(6, student.getCourse());
            ps.setString(7, student.getAddress());
            ps.setString(8, student.getUsername());
            ps.setString(9, student.getPasswordHash());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new DataAccessException("Inserting student affected 0 rows.", null);
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    student.setStudentId(generatedId);
                    return generatedId;
                }
                throw new DataAccessException("Inserting student did not return a generated ID.", null);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert student: " + student.getUsername(), e);
        }
    }

    @Override
    public boolean update(Student student) {
        // Choose SQL explicitly so a null/blank hash never overwrites the existing password.
        boolean updatePassword = student.getPasswordHash() != null && !student.getPasswordHash().isBlank();
        String sql = updatePassword ? UPDATE_WITH_PASSWORD_SQL : UPDATE_WITHOUT_PASSWORD_SQL;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender());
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
            throw new DataAccessException("Failed to update student id: " + student.getStudentId(), e);
        }
    }

    @Override
    public boolean updateContact(int studentId, String mobile, String address) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_CONTACT_SQL)) {
            ps.setString(1, mobile);
            ps.setString(2, address);
            ps.setInt(3, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update contact info for student id: " + studentId, e);
        }
    }

    @Override
    public boolean delete(int studentId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete student id: " + studentId, e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return exists(EXISTS_BY_USERNAME_SQL, username, "username");
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists(EXISTS_BY_EMAIL_SQL, email, "email");
    }

    @Override
    public List<Student> search(String query, String course, String sortBy, String sortDir, int page, int size) {
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(1, page);
        int offset = (safePage - 1) * safeSize;

        String orderColumn = resolveSortColumn(sortBy);
        String orderDirection = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";

        List<Object> params = new ArrayList<>();
        String whereClause = buildFilterWhere(query, course, params);
        // Only whitelisted static column/direction literals are appended; values stay parameterized.
        String sql = "SELECT " + SELECT_COLUMNS + " FROM students" + whereClause
                + " ORDER BY " + orderColumn + " " + orderDirection + ", student_id ASC LIMIT ? OFFSET ?";

        List<Student> students = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = bindParams(ps, params);
            ps.setInt(idx++, safeSize);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
            return students;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search students.", e);
        }
    }

    @Override
    public int count(String query, String course) {
        List<Object> params = new ArrayList<>();
        String whereClause = buildFilterWhere(query, course, params);
        String sql = "SELECT COUNT(*) FROM students" + whereClause;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count students.", e);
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
            throw new DataAccessException("Failed to compute counts by " + labelColumn + ".", e);
        }
    }

    private String buildFilterWhere(String query, String course, List<Object> params) {
        List<String> clauses = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            String pattern = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
            clauses.add("(LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(course) LIKE ?)");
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

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        return idx;
    }

    private String resolveSortColumn(String sortBy) {
        if (sortBy == null) {
            return "student_id";
        }
        return switch (sortBy.trim().toLowerCase(Locale.ROOT)) {
            case "name" -> "name";
            case "course" -> "course";
            case "email" -> "email";
            case "mobile" -> "mobile";
            case "age" -> "age";
            case "created" -> "created_at";
            default -> "student_id";
        };
    }

    private boolean exists(String sql, String value, String fieldName) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check uniqueness for student " + fieldName, e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getInt("student_id"));
        student.setName(rs.getString("name"));
        student.setAge(rs.getInt("age"));
        student.setGender(rs.getString("gender"));
        student.setEmail(rs.getString("email"));
        student.setMobile(rs.getString("mobile"));
        student.setCourse(rs.getString("course"));
        student.setAddress(rs.getString("address"));
        student.setUsername(rs.getString("username"));
        student.setPasswordHash(rs.getString("password_hash"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            student.setCreatedAt(createdAt.toLocalDateTime());
        }
        return student;
    }
}
