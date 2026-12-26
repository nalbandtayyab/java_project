package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Paginated collection wrapper")
public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        int total,
        int totalPages
) {}
