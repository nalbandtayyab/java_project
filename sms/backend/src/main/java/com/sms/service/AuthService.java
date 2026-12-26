package com.sms.service;

import com.sms.dao.AdminDao;
import com.sms.dao.StudentDao;
import com.sms.domain.Admin;
import com.sms.domain.Role;
import com.sms.domain.Student;
import com.sms.exception.AuthenticationException;
import com.sms.exception.LockedException;
import com.sms.security.LoginRateLimiter;
import com.sms.util.PasswordUtil;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Authenticates admin and student logins with rate limiting, constant-time BCrypt
 * verification, dummy-hash timing equalization, and automatic cost rehashing.
 */
public class AuthService {

    public record AuthResult(int userId, String username, Role role) {}

    private static final String INVALID_MESSAGE = "Invalid credentials.";

    private final AdminDao adminDao;
    private final StudentDao studentDao;
    private final PasswordUtil passwordUtil;
    private final LoginRateLimiter rateLimiter;

    public AuthService(AdminDao adminDao, StudentDao studentDao,
                       PasswordUtil passwordUtil, LoginRateLimiter rateLimiter) {
        this.adminDao = Objects.requireNonNull(adminDao, "adminDao must not be null");
        this.studentDao = Objects.requireNonNull(studentDao, "studentDao must not be null");
        this.passwordUtil = Objects.requireNonNull(passwordUtil, "passwordUtil must not be null");
        this.rateLimiter = Objects.requireNonNull(rateLimiter, "rateLimiter must not be null");
    }

    public AuthResult authenticate(Role role, String username, String password, String clientIp) {
        String normalizedUser = username == null ? "" : username.trim();
        OptionalLong lockedSeconds = rateLimiter.check(clientIp, normalizedUser);
        if (lockedSeconds.isPresent()) {
            throw new LockedException("Too many failed attempts.", lockedSeconds.getAsLong());
        }

        if (role == null || normalizedUser.isEmpty() || password == null || password.isEmpty()) {
            passwordUtil.verify(password == null ? "" : password, passwordUtil.getDummyHash());
            rateLimiter.recordFailure(clientIp, normalizedUser);
            throw new AuthenticationException(INVALID_MESSAGE);
        }

        return switch (role) {
            case ADMIN -> authenticateAdmin(normalizedUser, password, clientIp);
            case STUDENT -> authenticateStudent(normalizedUser, password, clientIp);
        };
    }

    private AuthResult authenticateAdmin(String username, String password, String clientIp) {
        Optional<Admin> adminOpt = adminDao.findByUsername(username);
        if (adminOpt.isEmpty()) {
            // Equalize timing so response latency does not leak valid usernames.
            passwordUtil.verify(password, passwordUtil.getDummyHash());
            rateLimiter.recordFailure(clientIp, username);
            throw new AuthenticationException(INVALID_MESSAGE);
        }

        Admin admin = adminOpt.get();
        if (!passwordUtil.verify(password, admin.getPasswordHash())) {
            rateLimiter.recordFailure(clientIp, username);
            throw new AuthenticationException(INVALID_MESSAGE);
        }

        rateLimiter.recordSuccess(clientIp, username);
        if (passwordUtil.needsRehash(admin.getPasswordHash())) {
            adminDao.updatePasswordHash(admin.getId(), passwordUtil.hash(password));
        }
        return new AuthResult(admin.getId(), admin.getUsername(), Role.ADMIN);
    }

    private AuthResult authenticateStudent(String username, String password, String clientIp) {
        Optional<Student> studentOpt = studentDao.findByUsername(username);
        if (studentOpt.isEmpty()) {
            passwordUtil.verify(password, passwordUtil.getDummyHash());
            rateLimiter.recordFailure(clientIp, username);
            throw new AuthenticationException(INVALID_MESSAGE);
        }

        Student student = studentOpt.get();
        if (!passwordUtil.verify(password, student.getPasswordHash())) {
            rateLimiter.recordFailure(clientIp, username);
            throw new AuthenticationException(INVALID_MESSAGE);
        }

        rateLimiter.recordSuccess(clientIp, username);
        if (passwordUtil.needsRehash(student.getPasswordHash())) {
            student.setPasswordHash(passwordUtil.hash(password));
            studentDao.update(student);
        }
        return new AuthResult(student.getStudentId(), student.getUsername(), Role.STUDENT);
    }
}
