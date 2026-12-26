package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Standard API error envelope shared by servlets, filters, and controllers")
public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String code,
        String message,
        List<FieldErrorDetail> fieldErrors,
        String requestId,
        Long retryAfterSeconds
) {
    public record FieldErrorDetail(String field, String message) {}
}
