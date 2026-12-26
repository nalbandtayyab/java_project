-- V6 (dev profile only): Sample subject-wise attendance records.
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
    UNION ALL SELECT 'neha06', 'Data Structures', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Present', NULL
    UNION ALL SELECT 'neha06', 'Database Systems', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'Late', NULL
) v ON v.username = s.username
ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks);
