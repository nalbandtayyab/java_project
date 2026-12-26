package com.sms.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Request and response DTO records for subject-wise daily attendance.
 */
public final class AttendanceDtos {

    private AttendanceDtos() {
    }

    @Schema(description = "Single student entry inside a batch attendance save")
    public record AttendanceEntryRequest(
            @NotNull(message = "Student ID is required.")
            Integer studentId,

            @NotBlank(message = "Status is required.")
            String status,

            @Size(max = 255, message = "Remarks must be at most 255 characters.")
            String remarks
    ) {}

    @Schema(description = "Batch attendance upsert request for a date and subject")
    public record AttendanceBatchRequest(
            @NotNull(message = "Date is required.")
            LocalDate date,

            @NotBlank(message = "Subject is required.")
            @Size(max = 100, message = "Subject must be at most 100 characters.")
            String subject,

            @NotEmpty(message = "At least one attendance entry is required.")
            @Valid
            List<AttendanceEntryRequest> entries
    ) {}

    public record AttendanceResponse(
            int attendanceId,
            int studentId,
            String studentName,
            String studentCourse,
            String subject,
            LocalDate date,
            String status,
            String remarks
    ) {}

    public record AttendanceSummaryResponse(
            Integer studentId,
            String course,
            String label,
            int total,
            int present,
            int late,
            int absent,
            double percentage
    ) {}

    public record AdminAttendanceOverviewResponse(
            AttendanceSummaryResponse overall,
            List<AttendanceSummaryResponse> byCourse,
            List<AttendanceSummaryResponse> perStudent,
            List<String> subjects,
            List<AttendanceResponse> records
    ) {}

    public record StudentAttendanceResponse(
            AttendanceSummaryResponse overall,
            List<AttendanceSummaryResponse> bySubject,
            List<AttendanceResponse> records
    ) {}
}
