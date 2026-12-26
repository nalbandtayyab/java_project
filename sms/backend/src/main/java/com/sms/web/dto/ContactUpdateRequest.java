package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Student self-service contact update payload (mobile and address only)")
public record ContactUpdateRequest(
        @NotBlank(message = "Mobile number is required.")
        @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits.")
        String mobile,

        @NotBlank(message = "Address is required.")
        @Size(max = 255, message = "Address must be at most 255 characters.")
        String address
) {}
