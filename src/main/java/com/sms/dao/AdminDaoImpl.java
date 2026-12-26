package com.sms.dao;

import com.sms.model.Admin;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

/**
 * Plain JDBC implementation of AdminDao using PreparedStatement and try-with-resources.
 */
public class AdminDaoImpl implements AdminDao {

    private static final String FIND_BY_USERNAME_SQL =
            "SELECT id, username, password_hash FROM admins WHERE username = ?";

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
                if (!rs.next()) {
                    return Optional.empty();
                }
                Admin admin = new Admin();
                admin.setId(rs.getInt("id"));
                admin.setUsername(rs.getString("username"));
                admin.setPasswordHash(rs.getString("password_hash"));
                return Optional.of(admin);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch admin by username: " + username, e);
        }
    }
}
