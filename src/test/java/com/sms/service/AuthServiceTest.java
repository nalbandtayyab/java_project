package com.sms.service;

import com.sms.dao.AdminDao;
import com.sms.model.Admin;
import com.sms.model.Student;
import com.sms.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        Admin admin = new Admin();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setPasswordHash(PasswordUtil.hash("Admin@123"));

        AdminDao adminDao = username ->
                "admin".equals(username) ? Optional.of(admin) : Optional.empty();

        StudentServiceTest.InMemoryStudentDao studentDao = new StudentServiceTest.InMemoryStudentDao();
        Student student = new Student();
        student.setName("Aarav");
        student.setAge(20);
        student.setGender("Male");
        student.setEmail("aarav@example.edu");
        student.setMobile("9876543210");
        student.setCourse("B.Tech CS");
        student.setAddress("14 MG Road");
        student.setUsername("aarav01");
        student.setPasswordHash(PasswordUtil.hash("Student@123"));
        studentDao.insert(student);

        authService = new AuthService(adminDao, studentDao);
    }

    @Test
    void authenticateAdminAcceptsValidCredentials() {
        Admin result = authService.authenticateAdmin(" admin ", "Admin@123");
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
    }

    @Test
    void authenticateAdminReturnsNullForWrongUsernameAndWrongPassword() {
        assertNull(authService.authenticateAdmin("unknown", "Admin@123"));
        assertNull(authService.authenticateAdmin("admin", "WrongPass"));
        assertNull(authService.authenticateAdmin("", "Admin@123"));
        assertNull(authService.authenticateAdmin("admin", null));
    }

    @Test
    void authenticateStudentAcceptsValidCredentials() {
        Student result = authService.authenticateStudent(" aarav01 ", "Student@123");
        assertNotNull(result);
        assertEquals("aarav01", result.getUsername());
    }

    @Test
    void authenticateStudentReturnsNullForWrongUsernameAndWrongPassword() {
        assertNull(authService.authenticateStudent("unknown01", "Student@123"));
        assertNull(authService.authenticateStudent("aarav01", "WrongPass"));
        assertNull(authService.authenticateStudent(null, "Student@123"));
        assertNull(authService.authenticateStudent("aarav01", ""));
    }
}
