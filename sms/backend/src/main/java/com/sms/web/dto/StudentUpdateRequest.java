package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Admin request to update a student record; blank or omitted password keeps existing hash")
public record StudentUpdateRequest(
        @NotBlank(message = "Name is required.")
        @Size(max = 100, message = "Name must be at most 100 characters.")
        String name,

        @NotNull(message = "Age is required.")
        @Min(value = 15, message = "Age must be between 15 and 100.")
        @Max(value = 100, message = "Age must be between 15 and 100.")
        Integer age,

        @NotBlank(message = "Gender is required.")
        @Pattern(regexp = "(?i)^(Male|Female|Other)$", message = "Gender must be Male, Female, or Other.")
        String gender,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 150, message = "Email must be at most 150 characters.")
        String email,

        @NotBlank(message = "Mobile number is required.")
        @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits.")
        String mobile,

        @NotBlank(message = "Course is required.")
        @Size(max = 100, message = "Course must be at most 100 characters.")
        String course,

        @NotBlank(message = "Address is required.")
        @Size(max = 255, message = "Address must be at most 255 characters.")
        String address,

        @NotBlank(message = "Username is required.")
        @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "Username must be 4-20 alphanumeric characters.")
        String username,

        @Pattern(regexp = "^$|^.{8,72}$", message = "New password must be between 8 and 72 characters.")
        String password
) {
    @Override
    public String toString() {
        return "StudentUpdateRequest[username=" + username + ", course=" + course + ", password=[REDACTED]]";
    }
}
