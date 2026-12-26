package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(description = "Full admin student record view (never includes passwordHash)")
public record StudentResponse(
        int studentId,
        String name,
        int age,
        String gender,
        String email,
        String mobile,
        String course,
        String address,
        String username,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
