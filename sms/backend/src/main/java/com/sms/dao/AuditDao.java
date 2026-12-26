package com.sms.dao;

import com.sms.domain.AuditEntry;

import java.sql.Connection;
import java.util.List;

/**
 * Plain JDBC data access contract for audit_log.
 */
public interface AuditDao {

    long insert(AuditEntry entry);

    long insert(Connection conn, AuditEntry entry);

    List<AuditEntry> findRecent(int limit);
}
