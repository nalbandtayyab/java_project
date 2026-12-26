package com.sms.dao;

import com.sms.domain.AuditAction;
import com.sms.domain.AuditEntry;
import com.sms.exception.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Plain JDBC implementation of AuditDao targeting audit_log.
 */
public class AuditDaoImpl implements AuditDao {

    private static final String INSERT_SQL =
            "INSERT INTO audit_log (actor_id, actor_username, action, entity_type, entity_id, summary) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String FIND_RECENT_SQL =
            "SELECT id, actor_id, actor_username, action, entity_type, entity_id, summary, created_at "
            + "FROM audit_log ORDER BY created_at DESC, id DESC LIMIT ?";

    private final DataSource dataSource;

    public AuditDaoImpl(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    @Override
    public long insert(AuditEntry entry) {
        try (Connection conn = dataSource.getConnection()) {
            return insert(conn, entry);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to open connection for audit insert.", e);
        }
    }

    @Override
    public long insert(Connection conn, AuditEntry entry) {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, entry.getActorId());
            ps.setString(2, entry.getActorUsername());
            ps.setString(3, entry.getAction().name());
            ps.setString(4, entry.getEntityType());
            if (entry.getEntityId() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, entry.getEntityId());
            }
            ps.setString(6, entry.getSummary());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    entry.setId(id);
                    return id;
                }
                throw new DataAccessException("Audit insert did not return a generated ID.", null);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert audit entry.", e);
        }
    }

    @Override
    public List<AuditEntry> findRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 200));
        List<AuditEntry> entries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_RECENT_SQL)) {
            ps.setInt(1, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapRow(rs));
                }
            }
            return entries;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch recent audit entries.", e);
        }
    }

    private AuditEntry mapRow(ResultSet rs) throws SQLException {
        AuditEntry entry = new AuditEntry();
        entry.setId(rs.getLong("id"));
        entry.setActorId(rs.getInt("actor_id"));
        entry.setActorUsername(rs.getString("actor_username"));
        entry.setAction(AuditAction.valueOf(rs.getString("action")));
        entry.setEntityType(rs.getString("entity_type"));
        int entityId = rs.getInt("entity_id");
        entry.setEntityId(rs.wasNull() ? null : entityId);
        entry.setSummary(rs.getString("summary"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            entry.setCreatedAt(created.toInstant().atOffset(ZoneOffset.UTC));
        }
        return entry;
    }
}
