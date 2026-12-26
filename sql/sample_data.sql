-- Student Management System - Sample Student Data
-- Run after sql/schema.sql: mysql -u root -p < sql/sample_data.sql
-- Default password for all sample students below: Student@123

USE student_management;

INSERT INTO students (name, age, gender, email, mobile, course, address, username, password_hash)
VALUES
    ('Aarav Sharma',   20, 'Male',   'aarav.sharma@example.edu',   '9876543210', 'B.Tech Computer Science', '14 MG Road, Bengaluru',       'aarav01',  '$2a$10$LJdpIcadTZZbM.nA1GLIuOR/MNebJIb8YFAbhMplhmTN0XBNekGg.'),
    ('Priya Nair',     21, 'Female', 'priya.nair@example.edu',     '9876543211', 'B.Sc Data Science',       '22 Marine Drive, Kochi',      'priya02',  '$2a$10$r8Zwl3XN57D6RFMXcO2WoOnEt/jIYA6bP4WJc/Al0iXoNbnNPn6KW'),
    ('Rohan Verma',    19, 'Male',   'rohan.verma@example.edu',    '9876543212', 'BCA',                     '8 Park Street, Kolkata',      'rohan03',  '$2a$10$pXB.JErkyko01rHs1RVOgeLHnQYrJ84HxzH9SOuhnqibDft8O8nRW'),
    ('Meera Kulkarni', 22, 'Female', 'meera.kulkarni@example.edu', '9876543213', 'M.Sc Computer Science',   '45 FC Road, Pune',            'meera04',  '$2a$10$sNzNpPCziTapZ4pJZtgq7eRjYT8s0jT14ipaUpXVbmmT5Nsnj//4.'),
    ('Alex Jordan',    20, 'Other',  'alex.jordan@example.edu',    '9876543214', 'B.Tech IT',               '19 Jubilee Hills, Hyderabad', 'alexj05',  '$2a$10$tEQYe2fyin9.9QHW5E7c6eR1axV281ewM5.TAIs5Yw4m6Pc93MWGK')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- Sample subject-wise attendance entries (idempotent via unique key)
INSERT INTO attendance (student_id, subject, attendance_date, status, remarks)
SELECT s.student_id, v.subject, v.attendance_date, v.status, v.remarks
FROM students s
JOIN (
    SELECT 'aarav01' AS username, 'Data Structures' AS subject, DATE_SUB(CURDATE(), INTERVAL 4 DAY) AS attendance_date, 'Present' AS status, NULL AS remarks
    UNION ALL SELECT 'aarav01', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Present', NULL
    UNION ALL SELECT 'aarav01', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'Late', 'Arrived 10 min late'
    UNION ALL SELECT 'aarav01', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'Present', NULL
    UNION ALL SELECT 'priya02', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'Present', NULL
    UNION ALL SELECT 'priya02', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Absent', 'Medical leave'
    UNION ALL SELECT 'priya02', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'Present', NULL
    UNION ALL SELECT 'rohan03', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'Late', NULL
    UNION ALL SELECT 'rohan03', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'Absent', NULL
    UNION ALL SELECT 'meera04', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Present', NULL
    UNION ALL SELECT 'meera04', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'Present', NULL
    UNION ALL SELECT 'alexj05', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Present', NULL
    UNION ALL SELECT 'alexj05', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'Absent', NULL
) v ON v.username = s.username
ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks);

