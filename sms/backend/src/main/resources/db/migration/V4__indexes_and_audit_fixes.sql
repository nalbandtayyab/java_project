-- V4: Align audit storage with AuditEntry (audit_log) and add created_at index.
-- Never edit applied V1__schema.sql; add schema adjustments here.

CREATE TABLE IF NOT EXISTS audit_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    actor_id       INT          NOT NULL,
    actor_username VARCHAR(50)  NOT NULL,
    action         VARCHAR(20)  NOT NULL,
    entity_type    VARCHAR(40)  NOT NULL,
    entity_id      INT          NULL,
    summary        VARCHAR(255) NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_audit_log_action CHECK (action IN ('CREATE', 'UPDATE', 'DELETE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_log_created_at ON audit_log (created_at);
CREATE INDEX idx_audit_log_entity     ON audit_log (entity_type, entity_id);
