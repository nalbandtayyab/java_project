package com.sms.service;

import com.sms.domain.Gender;
import com.sms.exception.ValidationException;
import com.sms.exception.ValidationException.FieldErrorItem;
import com.sms.util.PasswordUtil;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Single source of truth for student field validation across services and API handlers.
 */
public class StudentValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern MOBILE_PATTERN =
            Pattern.compile("^[0-9]{10}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9]{4,20}$");

    public void validateCreate(String name, Integer age, String genderRaw, String email,
                               String mobile, String course, String address, String username,
                               String password) {
        List<FieldErrorItem> errors = new ArrayList<>();
        validateBaseFields(name, age, genderRaw, email, mobile, course, address, username, errors);
        validatePassword(password, true, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed.", errors);
        }
    }

    public void validateUpdate(String name, Integer age, String genderRaw, String email,
                               String mobile, String course, String address, String username,
                               String optionalPassword) {
        List<FieldErrorItem> errors = new ArrayList<>();
        validateBaseFields(name, age, genderRaw, email, mobile, course, address, username, errors);
        validatePassword(optionalPassword, false, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed.", errors);
        }
    }

    public void validateContact(String mobile, String address) {
        List<FieldErrorItem> errors = new ArrayList<>();
        if (mobile == null || !MOBILE_PATTERN.matcher(mobile.trim()).matches()) {
            errors.add(new FieldErrorItem("mobile", "Mobile number must be exactly 10 digits."));
        }
        if (address == null || address.isBlank()) {
            errors.add(new FieldErrorItem("address", "Address is required."));
        } else if (address.trim().length() > 255) {
            errors.add(new FieldErrorItem("address", "Address must be at most 255 characters."));
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed.", errors);
        }
    }

    private void validateBaseFields(String name, Integer age, String genderRaw, String email,
                                    String mobile, String course, String address, String username,
                                    List<FieldErrorItem> errors) {
        if (name == null || name.isBlank()) {
            errors.add(new FieldErrorItem("name", "Name is required."));
        } else if (name.trim().length() > 100) {
            errors.add(new FieldErrorItem("name", "Name must be at most 100 characters."));
        }

        if (age == null || age < 15 || age > 100) {
            errors.add(new FieldErrorItem("age", "Age must be between 15 and 100."));
        }

        if (Gender.fromLabel(genderRaw) == null) {
            errors.add(new FieldErrorItem("gender", "Gender must be Male, Female, or Other."));
        }

        if (email == null || email.isBlank()) {
            errors.add(new FieldErrorItem("email", "Email is required."));
        } else {
            String trimmedEmail = email.trim();
            if (trimmedEmail.length() > 150 || !EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
                errors.add(new FieldErrorItem("email", "Enter a valid email address."));
            }
        }

        if (mobile == null || !MOBILE_PATTERN.matcher(mobile.trim()).matches()) {
            errors.add(new FieldErrorItem("mobile", "Mobile number must be exactly 10 digits."));
        }

        if (course == null || course.isBlank()) {
            errors.add(new FieldErrorItem("course", "Course is required."));
        } else if (course.trim().length() > 100) {
            errors.add(new FieldErrorItem("course", "Course must be at most 100 characters."));
        }

        if (address == null || address.isBlank()) {
            errors.add(new FieldErrorItem("address", "Address is required."));
        } else if (address.trim().length() > 255) {
            errors.add(new FieldErrorItem("address", "Address must be at most 255 characters."));
        }

        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            errors.add(new FieldErrorItem("username", "Username must be 4-20 alphanumeric characters."));
        }
    }

    private void validatePassword(String password, boolean required, List<FieldErrorItem> errors) {
        if (password == null || password.isEmpty()) {
            if (required) {
                errors.add(new FieldErrorItem("password", "Password is required."));
            }
            return;
        }
        if (password.isBlank() || password.length() < 8) {
            errors.add(new FieldErrorItem("password", "Password must be at least 8 characters."));
            return;
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > PasswordUtil.MAX_PASSWORD_BYTES) {
            errors.add(new FieldErrorItem("password", "Password must be at most 72 bytes."));
        }
    }
}
