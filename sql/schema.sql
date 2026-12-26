-- Student Management System - MySQL 8 Schema & Admin Seed
-- Run with: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS student_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_management;

-- Admin accounts (separate from students)
CREATE TABLE IF NOT EXISTS admins (
    id            INT          NOT NULL AUTO_INCREMENT,
    username      VARCHAR(20)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_admins_username UNIQUE (username),
    CONSTRAINT chk_admins_username CHECK (REGEXP_LIKE(username, '^[A-Za-z0-9]{4,20}$'))
) ENGINE=InnoDB;

-- Student records and login credentials
CREATE TABLE IF NOT EXISTS students (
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
    PRIMARY KEY (student_id),
    CONSTRAINT uq_students_email    UNIQUE (email),
    CONSTRAINT uq_students_username UNIQUE (username),
    CONSTRAINT chk_students_age      CHECK (age BETWEEN 15 AND 100),
    CONSTRAINT chk_students_gender   CHECK (gender IN ('Male', 'Female', 'Other')),
    CONSTRAINT chk_students_mobile   CHECK (REGEXP_LIKE(mobile, '^[0-9]{10}$')),
    CONSTRAINT chk_students_username CHECK (REGEXP_LIKE(username, '^[A-Za-z0-9]{4,20}$'))
) ENGINE=InnoDB;

-- Seed default admin account
-- Default credentials: username = admin, password = Admin@123
-- BCrypt hash generated with cost factor 10 ($2a$10$ format, compatible with jBCrypt 0.4)
INSERT INTO admins (username, password_hash)
VALUES ('admin', '$2a$10$k.XT0979gVHa04sUYqRXLuwIuToLN1PCH/EZRYNlWDk7EUhLklJMa')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- Subject-wise daily attendance records
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id   INT          NOT NULL AUTO_INCREMENT,
    student_id      INT          NOT NULL,
    subject         VARCHAR(100) NOT NULL,
    attendance_date DATE         NOT NULL,
    status          VARCHAR(10)  NOT NULL,
    remarks         VARCHAR(255) NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (attendance_id),
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id)
        REFERENCES students (student_id) ON DELETE CASCADE,
    CONSTRAINT uq_attendance_student_subject_date UNIQUE (student_id, subject, attendance_date),
    CONSTRAINT chk_attendance_status CHECK (status IN ('Present', 'Absent', 'Late'))
) ENGINE=InnoDB;

CREATE INDEX idx_attendance_date_subject ON attendance (attendance_date, subject);
CREATE INDEX idx_attendance_student_date ON attendance (student_id, attendance_date);

