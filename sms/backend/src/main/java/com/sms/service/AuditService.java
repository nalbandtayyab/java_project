package com.sms.service;

import com.sms.dao.AuditDao;
import com.sms.domain.AuditAction;
import com.sms.domain.AuditEntry;

import java.sql.Connection;
import java.util.List;
import java.util.Objects;

/**
 * Records plain-text lifecycle audit entries without leaking PII beyond name and ID.
 */
public class AuditService {

    public record Actor(int id, String username) {}

    private final AuditDao auditDao;

    public AuditService(AuditDao auditDao) {
        this.auditDao = Objects.requireNonNull(auditDao, "auditDao must not be null");
    }

    public long record(Connection conn, Actor actor, AuditAction action,
                       String entityType, Integer entityId, String summary) {
        String safeSummary = summary == null ? "" : summary.trim();
        if (safeSummary.length() > 255) {
            safeSummary = safeSummary.substring(0, 255);
        }
        AuditEntry entry = new AuditEntry(
                actor.id(),
                actor.username(),
                action,
                entityType,
                entityId,
                safeSummary
        );
        return auditDao.insert(conn, entry);
    }

    public List<AuditEntry> findRecent(int limit) {
        return auditDao.findRecent(limit);
    }
}
