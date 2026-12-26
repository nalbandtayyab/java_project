package com.sms.dao;

import com.sms.domain.Admin;
import com.sms.exception.DataAccessException;
import com.sms.exception.DuplicateKeyException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.Optional;

/**
 * Plain JDBC implementation of AdminDao.
 */
public class AdminDaoImpl implements AdminDao {

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    private static final String FIND_BY_USERNAME_SQL =
            "SELECT id, username, password_hash FROM admins WHERE username = ?";

    private static final String EXISTS_BY_USERNAME_SQL =
            "SELECT 1 FROM admins WHERE username = ? LIMIT 1";

    private static final String EXISTS_ANY_SQL =
            "SELECT 1 FROM admins LIMIT 1";

    private static final String INSERT_SQL =
            "INSERT INTO admins (username, password_hash) VALUES (?, ?)";

    private static final String UPDATE_PASSWORD_SQL =
            "UPDATE admins SET password_hash = ? WHERE id = ?";

    private final DataSource dataSource;

    public AdminDaoImpl(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    @Override
    public Optional<Admin> findByUsername(String username) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USERNAME_SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch admin by username.", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_USERNAME_SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check admin username existence.", e);
        }
    }

    @Override
    public boolean existsAny() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_ANY_SQL);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check whether any admin exists.", e);
        }
    }

    @Override
    public int insert(Admin admin) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, admin.getUsername());
            ps.setString(2, admin.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    admin.setId(id);
                    return id;
                }
                throw new DataAccessException("Admin insert did not return a generated ID.", null);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                throw new DuplicateKeyException("username", "Username already taken.", e);
            }
            throw new DataAccessException("Failed to insert admin.", e);
        }
    }

    @Override
    public boolean updatePasswordHash(int adminId, String passwordHash) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD_SQL)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update admin password hash.", e);
        }
    }

    private Admin mapRow(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setId(rs.getInt("id"));
        admin.setUsername(rs.getString("username"));
        admin.setPasswordHash(rs.getString("password_hash"));
        return admin;
    }
}
