package com.sms.service;

import com.sms.dao.AdminDao;
import com.sms.dao.StudentDao;
import com.sms.model.Admin;
import com.sms.model.Student;
import com.sms.util.PasswordUtil;

import java.util.Objects;
import java.util.Optional;

/**
 * Authenticates Admin and Student accounts using BCrypt hash verification.
 * Returns null on failure without revealing whether username or password was wrong.
 */
public class AuthService {

    private final AdminDao adminDao;
    private final StudentDao studentDao;

    public AuthService(AdminDao adminDao, StudentDao studentDao) {
        this.adminDao = Objects.requireNonNull(adminDao, "adminDao must not be null");
        this.studentDao = Objects.requireNonNull(studentDao, "studentDao must not be null");
    }

    public Admin authenticateAdmin(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            return null;
        }
        Optional<Admin> adminOpt = adminDao.findByUsername(username.trim());
        if (adminOpt.isEmpty()) {
            return null;
        }
        Admin admin = adminOpt.get();
        return PasswordUtil.verify(password, admin.getPasswordHash()) ? admin : null;
    }

    public Student authenticateStudent(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            return null;
        }
        Optional<Student> studentOpt = studentDao.findByUsername(username.trim());
        if (studentOpt.isEmpty()) {
            return null;
        }
        Student student = studentOpt.get();
        return PasswordUtil.verify(password, student.getPasswordHash()) ? student : null;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
