-- V1: Core schema for Student Management System (MySQL 8, InnoDB, utf8mb4)

CREATE TABLE admins (
    id            INT          NOT NULL AUTO_INCREMENT,
    username      VARCHAR(20)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_admins_username UNIQUE (username),
    CONSTRAINT chk_admins_username CHECK (REGEXP_LIKE(username, '^[A-Za-z0-9]{4,20}$'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE students (
    student_id    INT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    age           INT          NOT NULL,
    gender        VARCHAR(10)  NOT NULL,
    email         VARCHAR(150) NOT NULL,
    mobile        CHAR(10)     NOT NULL,
    course        VARCHAR(100) NOT NULL,
    address       VARCHAR(255) NOT NULL,
    username      VARCHAR(20)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id),
    CONSTRAINT uq_students_email    UNIQUE (email),
    CONSTRAINT uq_students_username UNIQUE (username),
    CONSTRAINT chk_students_age      CHECK (age BETWEEN 15 AND 100),
    CONSTRAINT chk_students_gender   CHECK (gender IN ('Male', 'Female', 'Other')),
    CONSTRAINT chk_students_mobile   CHECK (REGEXP_LIKE(mobile, '^[0-9]{10}$')),
    CONSTRAINT chk_students_username CHECK (REGEXP_LIKE(username, '^[A-Za-z0-9]{4,20}$'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Search & filter indexes
CREATE INDEX idx_students_name   ON students (name);
CREATE INDEX idx_students_course ON students (course);
-- username and email are already indexed via UNIQUE constraints

-- Audit trail for student lifecycle mutations
CREATE TABLE audit_logs (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    actor_role  VARCHAR(20)  NOT NULL,
    actor_id    INT          NOT NULL,
    actor_name  VARCHAR(50)  NOT NULL,
    action      VARCHAR(20)  NOT NULL,
    student_id  INT          NULL,
    details     VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_audit_action CHECK (action IN ('CREATE', 'UPDATE', 'DELETE', 'CONTACT_UPDATE', 'REGISTER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_student_id ON audit_logs (student_id);
CREATE INDEX idx_audit_created_at ON audit_logs (created_at);
