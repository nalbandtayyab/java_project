package com.sms.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.groups.Default;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void validStudentPassesDefaultAndOnCreateValidation() {
        Student student = validStudent();
        assertTrue(validator.validate(student, Default.class, Student.OnCreate.class).isEmpty());
    }

    @Test
    void ageOutOfRangeOrNullFails() {
        Student tooYoung = validStudent();
        tooYoung.setAge(14);
        assertTrue(hasViolationOn(validator.validate(tooYoung), "age"));

        Student tooOld = validStudent();
        tooOld.setAge(101);
        assertTrue(hasViolationOn(validator.validate(tooOld), "age"));

        Student missing = validStudent();
        missing.setAge(null);
        assertTrue(hasViolationOn(validator.validate(missing), "age"));
    }

    @Test
    void mobileMustBeExactlyTenDigits() {
        for (String bad : new String[]{"12345", "12345678901", "98765abcde", ""}) {
            Student student = validStudent();
            student.setMobile(bad);
            assertTrue(hasViolationOn(validator.validate(student), "mobile"),
                    "Expected mobile violation for: " + bad);
        }
    }

    @Test
    void genderMustBeInAllowedSet() {
        for (String bad : new String[]{"Unknown", "male", ""}) {
            Student student = validStudent();
            student.setGender(bad);
            assertTrue(hasViolationOn(validator.validate(student), "gender"),
                    "Expected gender violation for: " + bad);
        }
    }

    @Test
    void usernameMustBe4To20Alphanumeric() {
        for (String bad : new String[]{"abc", "a".repeat(21), "bad_name", ""}) {
            Student student = validStudent();
            student.setUsername(bad);
            assertTrue(hasViolationOn(validator.validate(student), "username"),
                    "Expected username violation for: " + bad);
        }
    }

    @Test
    void emailMustBeValid() {
        for (String bad : new String[]{"not-an-email", "missing-domain@", ""}) {
            Student student = validStudent();
            student.setEmail(bad);
            assertTrue(hasViolationOn(validator.validate(student), "email"),
                    "Expected email violation for: " + bad);
        }
    }

    @Test
    void passwordRulesDifferByValidationGroup() {
        Student noPassword = validStudent();
        noPassword.setPassword(null);
        assertFalse(hasViolationOn(validator.validate(noPassword, Default.class), "password"));
        assertTrue(hasViolationOn(validator.validate(noPassword, Default.class, Student.OnCreate.class), "password"));

        Student emptyOnEdit = validStudent();
        emptyOnEdit.setPassword("");
        assertFalse(hasViolationOn(validator.validate(emptyOnEdit, Default.class, Student.OnUpdate.class), "password"));

        Student shortOnEdit = validStudent();
        shortOnEdit.setPassword("short");
        assertTrue(hasViolationOn(validator.validate(shortOnEdit, Default.class, Student.OnUpdate.class), "password"));
    }

    private Student validStudent() {
        Student s = new Student();
        s.setName("Aarav Sharma");
        s.setAge(20);
        s.setGender("Male");
        s.setEmail("aarav.sharma@example.edu");
        s.setMobile("9876543210");
        s.setCourse("B.Tech Computer Science");
        s.setAddress("14 MG Road, Bengaluru");
        s.setUsername("aarav01");
        s.setPassword("Student@123");
        return s;
    }

    private boolean hasViolationOn(Set<ConstraintViolation<Student>> violations, String property) {
        return violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }
}
