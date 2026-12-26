package com.sms.service;

import com.sms.dao.DataAccessException;
import com.sms.dao.StudentDao;
import com.sms.model.Student;
import com.sms.util.PasswordUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Business logic for student registration, profile updates, and admin CRUD.
 */
public class StudentService {

    private static final int MYSQL_DUPLICATE_KEY_ERROR = 1062;

    private final StudentDao studentDao;

    public StudentService(StudentDao studentDao) {
        this.studentDao = Objects.requireNonNull(studentDao, "studentDao must not be null");
    }

    public List<Student> listAll() {
        return studentDao.findAll();
    }

    public List<Student> search(String query, String course, String sortBy, String sortDir, int page, int size) {
        return studentDao.search(query, course, sortBy, sortDir, page, size);
    }

    public int count(String query, String course) {
        return studentDao.count(query, course);
    }

    public Map<String, Integer> countByCourse() {
        return studentDao.countByCourse();
    }

    public Map<String, Integer> countByGender() {
        return studentDao.countByGender();
    }

    public List<Student> findRecent(int limit) {
        return studentDao.findRecent(limit);
    }

    public Optional<Student> getById(int studentId) {
        return studentDao.findById(studentId);
    }

    public Optional<Student> getOwnProfile(int studentId) {
        return studentDao.findById(studentId);
    }

    /**
     * Self-registration entry point: enforces unique username/email and BCrypt-hashes password.
     */
    public int register(Student student) {
        normalizeFields(student);

        if (studentDao.existsByUsername(student.getUsername())) {
            throw new DuplicateException("username", "That username is already taken.");
        }
        if (studentDao.existsByEmail(student.getEmail())) {
            throw new DuplicateException("email", "That email address is already registered.");
        }

        student.setPasswordHash(PasswordUtil.hash(student.getPassword()));
        student.setPassword(null);

        try {
            return studentDao.insert(student);
        } catch (DataAccessException e) {
            throw translateDuplicateIfApplicable(e);
        }
    }

    public int adminAdd(Student student) {
        return register(student);
    }

    /**
     * Admin update: validates uniqueness when username/email changes and only
     * re-hashes the password when a new non-blank password was entered.
     */
    public boolean adminUpdate(Student student) {
        if (student.getStudentId() == null) {
            throw new IllegalArgumentException("Student ID is required for update.");
        }
        Optional<Student> existingOpt = studentDao.findById(student.getStudentId());
        if (existingOpt.isEmpty()) {
            return false;
        }
        Student existing = existingOpt.get();
        normalizeFields(student);

        if (!existing.getUsername().equalsIgnoreCase(student.getUsername())
                && studentDao.existsByUsername(student.getUsername())) {
            throw new DuplicateException("username", "That username is already taken.");
        }
        if (!existing.getEmail().equalsIgnoreCase(student.getEmail())
                && studentDao.existsByEmail(student.getEmail())) {
            throw new DuplicateException("email", "That email address is already registered.");
        }

        String newPassword = student.getPassword();
        if (newPassword != null && !newPassword.isBlank()) {
            student.setPasswordHash(PasswordUtil.hash(newPassword));
        } else {
            // Null signals StudentDaoImpl.update to keep the existing password_hash intact.
            student.setPasswordHash(null);
        }
        student.setPassword(null);

        try {
            return studentDao.update(student);
        } catch (DataAccessException e) {
            throw translateDuplicateIfApplicable(e);
        }
    }

    public boolean delete(int studentId) {
        return studentDao.delete(studentId);
    }

    public boolean updateContact(int studentId, String mobile, String address) {
        String cleanMobile = mobile == null ? "" : mobile.trim();
        String cleanAddress = address == null ? "" : address.trim();
        return studentDao.updateContact(studentId, cleanMobile, cleanAddress);
    }

    private void normalizeFields(Student student) {
        if (student.getName() != null) {
            student.setName(student.getName().trim());
        }
        if (student.getGender() != null) {
            student.setGender(student.getGender().trim());
        }
        if (student.getEmail() != null) {
            student.setEmail(student.getEmail().trim().toLowerCase());
        }
        if (student.getMobile() != null) {
            student.setMobile(student.getMobile().trim());
        }
        if (student.getCourse() != null) {
            student.setCourse(student.getCourse().trim());
        }
        if (student.getAddress() != null) {
            student.setAddress(student.getAddress().trim());
        }
        if (student.getUsername() != null) {
            student.setUsername(student.getUsername().trim());
        }
    }

    private RuntimeException translateDuplicateIfApplicable(DataAccessException e) {
        if (e.getCause() instanceof SQLException sqlEx && sqlEx.getErrorCode() == MYSQL_DUPLICATE_KEY_ERROR) {
            String msg = sqlEx.getMessage() == null ? "" : sqlEx.getMessage().toLowerCase();
            if (msg.contains("uq_students_email") || msg.contains("email")) {
                return new DuplicateException("email", "That email address is already registered.");
            }
            if (msg.contains("uq_students_username") || msg.contains("username")) {
                return new DuplicateException("username", "That username is already taken.");
            }
            return new DuplicateException("username", "A student with that username or email already exists.");
        }
        return e;
    }
}
