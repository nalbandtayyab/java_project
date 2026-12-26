package com.sms.service;

import com.sms.dao.AttendanceDao;
import com.sms.dao.TransactionRunner;
import com.sms.domain.AttendanceRecord;
import com.sms.domain.AttendanceStatus;
import com.sms.domain.AttendanceSummary;
import com.sms.domain.AuditAction;
import com.sms.exception.NotFoundException;
import com.sms.exception.ValidationException;
import com.sms.exception.ValidationException.FieldErrorItem;
import com.sms.service.AuditService.Actor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Business logic for subject-wise daily attendance marking and summaries.
 */
public class AttendanceService {

    public record AttendanceItem(int studentId, String status, String remarks) {}

    public record AdminOverview(
            AttendanceSummary overall,
            List<AttendanceSummary> byCourse,
            List<AttendanceSummary> perStudent,
            List<String> subjects,
            List<AttendanceRecord> records
    ) {}

    public record StudentOverview(
            AttendanceSummary overall,
            List<AttendanceSummary> bySubject,
            List<AttendanceRecord> records
    ) {}

    private final AttendanceDao attendanceDao;
    private final TransactionRunner txRunner;
    private final AuditService auditService;

    public AttendanceService(AttendanceDao attendanceDao,
                             TransactionRunner txRunner,
                             AuditService auditService) {
        this.attendanceDao = Objects.requireNonNull(attendanceDao, "attendanceDao must not be null");
        this.txRunner = Objects.requireNonNull(txRunner, "txRunner must not be null");
        this.auditService = Objects.requireNonNull(auditService, "auditService must not be null");
    }

    public int saveBatch(Actor actor, LocalDate date, String subject, List<AttendanceItem> items) {
        List<FieldErrorItem> errors = new ArrayList<>();
        if (date == null) {
            errors.add(new FieldErrorItem("date", "Attendance date is required."));
        }
        String cleanSubject = subject == null ? "" : subject.trim();
        if (cleanSubject.isEmpty() || cleanSubject.length() > 100) {
            errors.add(new FieldErrorItem("subject", "Subject is required (max 100 characters)."));
        }
        if (items == null || items.isEmpty()) {
            errors.add(new FieldErrorItem("entries", "At least one attendance entry is required."));
        }
        List<AttendanceRecord> records = new ArrayList<>();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                AttendanceItem item = items.get(i);
                AttendanceStatus status = AttendanceStatus.fromLabel(item.status());
                if (status == null) {
                    errors.add(new FieldErrorItem("entries[" + i + "].status", "Status must be Present, Absent, or Late."));
                    continue;
                }
                String remarks = item.remarks() == null ? null : item.remarks().trim();
                if (remarks != null && remarks.length() > 255) {
                    errors.add(new FieldErrorItem("entries[" + i + "].remarks", "Remarks must be at most 255 characters."));
                    continue;
                }
                AttendanceRecord rec = new AttendanceRecord();
                rec.setStudentId(item.studentId());
                rec.setSubject(cleanSubject);
                rec.setAttendanceDate(date);
                rec.setStatus(status);
                rec.setRemarks(remarks == null || remarks.isEmpty() ? null : remarks);
                records.add(rec);
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed.", errors);
        }

        return txRunner.inTransaction(conn -> {
            attendanceDao.upsertBatch(conn, records);
            auditService.record(conn, actor, AuditAction.UPDATE, "attendance", null,
                    "Marked " + records.size() + " attendance entry(ies) for " + cleanSubject + " on " + date);
            return records.size();
        });
    }

    public AdminOverview getAdminOverview(LocalDate date, String subject, String course, Integer studentId) {
        return new AdminOverview(
                attendanceDao.summarizeOverall(),
                attendanceDao.summarizeByCourse(),
                attendanceDao.summarizePerStudent(course),
                attendanceDao.distinctSubjects(),
                attendanceDao.findFiltered(date, subject, course, studentId)
        );
    }

    public StudentOverview getStudentOverview(int studentId, String subject) {
        return new StudentOverview(
                attendanceDao.summarizeByStudent(studentId),
                attendanceDao.summarizeBySubjectForStudent(studentId),
                attendanceDao.findFiltered(null, subject, null, studentId)
        );
    }

    public void delete(Actor actor, int attendanceId) {
        txRunner.inTransaction(conn -> {
            boolean deleted = attendanceDao.delete(conn, attendanceId);
            if (!deleted) {
                throw new NotFoundException("Attendance record not found.");
            }
            auditService.record(conn, actor, AuditAction.DELETE, "attendance", attendanceId,
                    "Deleted attendance record #" + attendanceId);
            return null;
        });
    }
}
