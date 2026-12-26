package com.sms.dao;

import com.sms.exception.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Executes multi-step JDBC operations (e.g., student write + audit log insert)
 * on a single Connection with commit and rollback semantics.
 */
public class TransactionRunner {

    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection conn) throws SQLException;
    }

    private final DataSource dataSource;

    public TransactionRunner(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    public <T> T inTransaction(SqlWork<T> work) {
        try (Connection conn = dataSource.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                T result = work.execute(conn);
                conn.commit();
                return result;
            } catch (RuntimeException | SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException suppressed) {
                    ex.addSuppressed(suppressed);
                }
                if (ex instanceof RuntimeException re) {
                    throw re;
                }
                throw new DataAccessException("Transaction failed.", ex);
            } finally {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                    /* Connection is being returned to the pool/closed. */
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to acquire JDBC connection for transaction.", e);
        }
    }
}
