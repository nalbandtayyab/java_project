package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authenticated session identity")
public record AuthMeResponse(int userId, String role, String username) {}
