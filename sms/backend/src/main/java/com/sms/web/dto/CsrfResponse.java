package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "CSRF token and optional username from the HttpOnly remember cookie")
public record CsrfResponse(String csrfToken, String rememberedUsername) {}
