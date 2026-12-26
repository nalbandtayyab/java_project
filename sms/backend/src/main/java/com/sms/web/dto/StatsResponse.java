package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Admin dashboard enrollment statistics and recent students")
public record StatsResponse(
        int total,
        int courseCount,
        OffsetDateTime newestRegistration,
        List<CourseCount> byCourse,
        List<GenderCount> byGender,
        List<String> courses,
        List<StudentSummary> recent
) {
    public record CourseCount(String course, int count) {}
    public record GenderCount(String gender, int count) {}
}
