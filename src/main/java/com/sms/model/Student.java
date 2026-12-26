package com.sms.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Student domain model and form-backing object for Spring MVC binding.
 */
public class Student {

    /** Validation group used when creating a new student (self-register or admin add). */
    public interface OnCreate {}

    /** Validation group used when an admin edits an existing student (password is optional). */
    public interface OnUpdate {}

    private Integer studentId;

    @NotBlank(message = "Name is required.")
    @Size(max = 100, message = "Name must be at most 100 characters.")
    private String name;

    @NotNull(message = "Age is required.")
    @Min(value = 15, message = "Age must be between 15 and 100.")
    @Max(value = 100, message = "Age must be between 15 and 100.")
    private Integer age;

    @NotBlank(message = "Gender is required.")
    @Pattern(regexp = "^(Male|Female|Other)$", message = "Gender must be Male, Female, or Other.")
    private String gender;

    @NotBlank(message = "Email is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 150, message = "Email must be at most 150 characters.")
    private String email;

    @NotBlank(message = "Mobile number is required.")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits.")
    private String mobile;

    @NotBlank(message = "Course is required.")
    @Size(max = 100, message = "Course must be at most 100 characters.")
    private String course;

    @NotBlank(message = "Address is required.")
    @Size(max = 255, message = "Address must be at most 255 characters.")
    private String address;

    @NotBlank(message = "Username is required.")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "Username must be 4-20 alphanumeric characters.")
    private String username;

    // Stored BCrypt hash from the database; never displayed in forms or logs.
    private String passwordHash;

    // Transient plain password from forms only; never persisted directly.
    @NotBlank(groups = OnCreate.class, message = "Password is required.")
    @Size(min = 8, max = 72, groups = OnCreate.class, message = "Password must be between 8 and 72 characters.")
    @Pattern(regexp = "^$|^.{8,72}$", groups = OnUpdate.class,
             message = "New password must be between 8 and 72 characters.")
    private transient String password;

    private LocalDateTime createdAt;

    public Student() {
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns up to two uppercase initials derived from name or username for avatars.
     */
    public String getInitials() {
        String source = (name != null && !name.isBlank()) ? name.trim() : username;
        if (source == null || source.isBlank()) {
            return "?";
        }
        String[] parts = source.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
        }
        return source.substring(0, Math.min(2, source.length())).toUpperCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        // Omit password and passwordHash so credentials are never leaked in logs.
        return "Student{studentId=" + studentId
                + ", name='" + name + '\''
                + ", age=" + age
                + ", gender='" + gender + '\''
                + ", email='" + email + '\''
                + ", mobile='" + mobile + '\''
                + ", course='" + course + '\''
                + ", username='" + username + '\''
                + '}';
    }
}
