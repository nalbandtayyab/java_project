package com.sms.service;

import com.sms.dao.StudentDao;
import com.sms.dao.TransactionRunner;
import com.sms.domain.AuditAction;
import com.sms.domain.Gender;
import com.sms.domain.PageRequest;
import com.sms.domain.PageResult;
import com.sms.domain.Student;
import com.sms.exception.DuplicateFieldException;
import com.sms.exception.DuplicateKeyException;
import com.sms.exception.NotFoundException;
import com.sms.service.AuditService.Actor;
import com.sms.util.PasswordUtil;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Business logic for student self-service and admin CRUD operations.
 * Multi-step writes execute inside TransactionRunner alongside AuditService entries.
 */
public class StudentService {

    public record StudentWriteCommand(
            String name,
            Integer age,
            String gender,
            String email,
            String mobile,
            String course,
            String address,
            String username,
            String password
    ) {}

    private final StudentDao studentDao;
    private final TransactionRunner txRunner;
    private final AuditService auditService;
    private final PasswordUtil passwordUtil;
    private final StudentValidator validator;

    public StudentService(StudentDao studentDao, TransactionRunner txRunner,
                          AuditService auditService, PasswordUtil passwordUtil,
                          StudentValidator validator) {
        this.studentDao = Objects.requireNonNull(studentDao, "studentDao must not be null");
        this.txRunner = Objects.requireNonNull(txRunner, "txRunner must not be null");
        this.auditService = Objects.requireNonNull(auditService, "auditService must not be null");
        this.passwordUtil = Objects.requireNonNull(passwordUtil, "passwordUtil must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    public Student register(StudentWriteCommand cmd) {
        validator.validateCreate(cmd.name(), cmd.age(), cmd.gender(), cmd.email(),
                cmd.mobile(), cmd.course(), cmd.address(), cmd.username(), cmd.password());

        Student student = buildNormalizedStudent(cmd);
        checkDuplicatesForCreate(student.getUsername(), student.getEmail());
        student.setPasswordHash(passwordUtil.hash(cmd.password()));

        try {
            return txRunner.inTransaction(conn -> {
                int id = studentDao.insert(conn, student);
                auditService.record(conn, new Actor(id, student.getUsername()), AuditAction.CREATE,
                        "student", id, "Self-registered " + student.getName() + " (#" + id + ")");
                return studentDao.findById(id).orElse(student);
            });
        } catch (DuplicateKeyException e) {
            throw new DuplicateFieldException(e.getField(), e.getMessage());
        }
    }

    public Student adminCreate(Actor actor, StudentWriteCommand cmd) {
        validator.validateCreate(cmd.name(), cmd.age(), cmd.gender(), cmd.email(),
                cmd.mobile(), cmd.course(), cmd.address(), cmd.username(), cmd.password());

        Student student = buildNormalizedStudent(cmd);
        checkDuplicatesForCreate(student.getUsername(), student.getEmail());
        student.setPasswordHash(passwordUtil.hash(cmd.password()));

        try {
            return txRunner.inTransaction(conn -> {
                int id = studentDao.insert(conn, student);
                auditService.record(conn, actor, AuditAction.CREATE,
                        "student", id, "Created student " + student.getName() + " (#" + id + ")");
                return studentDao.findById(id).orElse(student);
            });
        } catch (DuplicateKeyException e) {
            throw new DuplicateFieldException(e.getField(), e.getMessage());
        }
    }

    public Student adminUpdate(Actor actor, int studentId, StudentWriteCommand cmd) {
        Student existing = studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found."));

        validator.validateUpdate(cmd.name(), cmd.age(), cmd.gender(), cmd.email(),
                cmd.mobile(), cmd.course(), cmd.address(), cmd.username(), cmd.password());

        Student updated = buildNormalizedStudent(cmd);
        updated.setStudentId(studentId);

        if (studentDao.existsByUsername(updated.getUsername(), studentId)) {
            throw new DuplicateFieldException("username", "Username already taken.");
        }
        if (studentDao.existsByEmail(updated.getEmail(), studentId)) {
            throw new DuplicateFieldException("email", "Email already registered.");
        }

        boolean passwordChanged = cmd.password() != null && !cmd.password().isBlank();
        updated.setPasswordHash(passwordChanged ? passwordUtil.hash(cmd.password()) : null);

        try {
            return txRunner.inTransaction(conn -> {
                boolean ok = studentDao.update(conn, updated);
                if (!ok) {
                    throw new NotFoundException("Student not found.");
                }
                String note = passwordChanged
                        ? "Updated student " + updated.getName() + " (#" + studentId + ") with password change"
                        : "Updated student " + updated.getName() + " (#" + studentId + ")";
                auditService.record(conn, actor, AuditAction.UPDATE, "student", studentId, note);
                return studentDao.findById(studentId).orElse(existing);
            });
        } catch (DuplicateKeyException e) {
            throw new DuplicateFieldException(e.getField(), e.getMessage());
        }
    }

    public void adminDelete(Actor actor, int studentId) {
        Student existing = studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found."));

        txRunner.inTransaction(conn -> {
            boolean deleted = studentDao.delete(conn, studentId);
            if (!deleted) {
                throw new NotFoundException("Student not found.");
            }
            auditService.record(conn, actor, AuditAction.DELETE, "student", studentId,
                    "Deleted student " + existing.getName() + " (#" + studentId + ")");
            return null;
        });
    }

    public Student adminGet(int studentId) {
        return studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found."));
    }

    public PageResult<Student> adminSearch(PageRequest request) {
        int total = studentDao.count(request.getQ(), request.getCourse());
        List<Student> items = studentDao.search(request);
        return new PageResult<>(items, request.getPage(), request.getSize(), total);
    }

    public Student getOwnProfile(int studentId) {
        return studentDao.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student profile not found."));
    }

    public Student updateContact(Actor actor, int studentId, String mobile, String address) {
        validator.validateContact(mobile, address);
        String cleanMobile = mobile.trim();
        String cleanAddress = address.trim();

        return txRunner.inTransaction(conn -> {
            boolean updated = studentDao.updateContact(conn, studentId, cleanMobile, cleanAddress);
            if (!updated) {
                throw new NotFoundException("Student profile not found.");
            }
            auditService.record(conn, actor, AuditAction.UPDATE, "student", studentId,
                    "Updated contact details for student #" + studentId);
            return studentDao.findById(studentId)
                    .orElseThrow(() -> new NotFoundException("Student profile not found."));
        });
    }

    private void checkDuplicatesForCreate(String username, String email) {
        if (studentDao.existsByUsername(username)) {
            throw new DuplicateFieldException("username", "Username already taken.");
        }
        if (studentDao.existsByEmail(email)) {
            throw new DuplicateFieldException("email", "Email already registered.");
        }
    }

    private Student buildNormalizedStudent(StudentWriteCommand cmd) {
        Student student = new Student();
        student.setName(cmd.name().trim());
        student.setAge(cmd.age());
        student.setGender(Gender.fromLabel(cmd.gender()));
        student.setEmail(cmd.email().trim().toLowerCase(Locale.ROOT));
        student.setMobile(cmd.mobile().trim());
        student.setCourse(cmd.course().trim());
        student.setAddress(cmd.address().trim());
        student.setUsername(cmd.username().trim());
        return student;
    }
}
