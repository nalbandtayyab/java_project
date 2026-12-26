package com.sms.web.controller;

import com.sms.domain.AttendanceRecord;
import com.sms.domain.AttendanceSummary;
import com.sms.security.SessionKeys;
import com.sms.service.AttendanceService;
import com.sms.service.AttendanceService.AdminOverview;
import com.sms.service.AttendanceService.AttendanceItem;
import com.sms.service.AuditService.Actor;
import com.sms.web.dto.AttendanceDtos.AdminAttendanceOverviewResponse;
import com.sms.web.dto.AttendanceDtos.AttendanceBatchRequest;
import com.sms.web.dto.AttendanceDtos.AttendanceResponse;
import com.sms.web.dto.AttendanceDtos.AttendanceSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Admin subject-wise daily attendance endpoints (/api/v1/admin/attendance).
 */
@RestController
@RequestMapping("/admin/attendance")
@Tag(name = "Admin Attendance")
public class AdminAttendanceController {

    private final AttendanceService attendanceService;

    public AdminAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = Objects.requireNonNull(attendanceService, "attendanceService must not be null");
    }

    @GetMapping
    @Operation(summary = "Return attendance overview, per-student percentages, subjects, and filtered records")
    public AdminAttendanceOverviewResponse overview(
            @RequestParam(name = "date", required = false) String dateRaw,
            @RequestParam(name = "subject", required = false) String subject,
            @RequestParam(name = "course", required = false) String course,
            @RequestParam(name = "studentId", required = false) Integer studentId
    ) {
        LocalDate date = parseOptionalDate(dateRaw);
        AdminOverview data = attendanceService.getAdminOverview(date, subject, course, studentId);
        return new AdminAttendanceOverviewResponse(
                toSummary(data.overall()),
                data.byCourse().stream().map(AdminAttendanceController::toSummary).toList(),
                data.perStudent().stream().map(AdminAttendanceController::toSummary).toList(),
                data.subjects(),
                data.records().stream().map(AdminAttendanceController::toResponse).toList()
        );
    }

    @PostMapping
    @Operation(summary = "Save or update batch attendance for a date and subject")
    public Map<String, Object> saveBatch(@Valid @RequestBody AttendanceBatchRequest body,
                                         HttpServletRequest request) {
        List<AttendanceItem> items = body.entries().stream()
                .map(e -> new AttendanceItem(e.studentId(), e.status(), e.remarks()))
                .toList();
        int count = attendanceService.saveBatch(actorFrom(request), body.date(), body.subject(), items);
        return Map.of("saved", count, "date", body.date().toString(), "subject", body.subject().trim());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an attendance record by ID")
    public ResponseEntity<Void> delete(@PathVariable("id") int id, HttpServletRequest request) {
        attendanceService.delete(actorFrom(request), id);
        return ResponseEntity.noContent().build();
    }

    static AttendanceResponse toResponse(AttendanceRecord r) {
        return new AttendanceResponse(
                r.getAttendanceId(),
                r.getStudentId(),
                r.getStudentName(),
                r.getStudentCourse(),
                r.getSubject(),
                r.getAttendanceDate(),
                r.getStatus() == null ? "" : r.getStatus().getLabel(),
                r.getRemarks()
        );
    }

    static AttendanceSummaryResponse toSummary(AttendanceSummary s) {
        return new AttendanceSummaryResponse(
                s.studentId(), s.course(), s.label(), s.total(), s.present(), s.late(), s.absent(), s.percentage());
    }

    private Actor actorFrom(HttpServletRequest request) {
        int id = (Integer) request.getAttribute(SessionKeys.USER_ID);
        String username = (String) request.getAttribute(SessionKeys.USERNAME);
        return new Actor(id, username);
    }

    private LocalDate parseOptionalDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
