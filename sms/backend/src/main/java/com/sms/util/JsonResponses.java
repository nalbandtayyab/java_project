package com.sms.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.security.SessionKeys;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Writes consistent JSON payloads and error envelopes across servlets, filters,
 * and interceptors using the shared Jackson ObjectMapper.
 */
public class JsonResponses {

    public record ErrorField(String field, String message) {}

    private final ObjectMapper objectMapper;

    public JsonResponses(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    public void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        objectMapper.writeValue(response.getOutputStream(), body);
    }

    public void writeError(HttpServletResponse response, int status, String code,
                           String message, List<ErrorField> fieldErrors) throws IOException {
        writeError(response, status, code, message, fieldErrors, null);
    }

    public void writeError(HttpServletResponse response, int status, String code,
                           String message, List<ErrorField> fieldErrors,
                           Long retryAfterSeconds) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now(ZoneOffset.UTC));
        body.put("status", status);
        body.put("code", code);
        body.put("message", message);
        body.put("fieldErrors", fieldErrors == null ? List.of() : fieldErrors);
        String requestId = MDC.get(SessionKeys.MDC_REQUEST_ID);
        if (requestId != null && !requestId.isBlank()) {
            body.put("requestId", requestId);
        }
        if (retryAfterSeconds != null) {
            body.put("retryAfterSeconds", retryAfterSeconds);
        }
        writeJson(response, status, body);
    }
}
