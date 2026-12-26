package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(description = "Compact student row for directory listings")
public record StudentSummary(
        int id,
        String name,
        String course,
        String email,
        String mobile,
        int age,
        String gender,
        OffsetDateTime createdAt
) {}
