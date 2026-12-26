-- V5: Subject-wise daily attendance table (MySQL 8, InnoDB, utf8mb4)

CREATE TABLE attendance (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_attendance_date_subject ON attendance (attendance_date, subject);
CREATE INDEX idx_attendance_student_date ON attendance (student_id, attendance_date);
