package com.sms.web.controller;

import com.sms.security.SessionKeys;
import com.sms.service.AttendanceService;
import com.sms.service.AttendanceService.StudentOverview;
import com.sms.web.dto.AttendanceDtos.StudentAttendanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * Student read-only attendance endpoint (/api/v1/student/attendance).
 * Resolves student ID strictly from the session attribute set by AuthFilter.
 */
@RestController
@RequestMapping("/student/attendance")
@Tag(name = "Student Attendance")
public class StudentAttendanceController {

    private final AttendanceService attendanceService;

    public StudentAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = Objects.requireNonNull(attendanceService, "attendanceService must not be null");
    }

    @GetMapping
    @Operation(summary = "Return the signed-in student's subject-wise attendance summary and history")
    public StudentAttendanceResponse getOwnAttendance(
            @RequestParam(name = "subject", required = false) String subject,
            HttpServletRequest request
    ) {
        int studentId = (Integer) request.getAttribute(SessionKeys.USER_ID);
        StudentOverview data = attendanceService.getStudentOverview(studentId, subject);
        return new StudentAttendanceResponse(
                AdminAttendanceController.toSummary(data.overall()),
                data.bySubject().stream().map(AdminAttendanceController::toSummary).toList(),
                data.records().stream().map(AdminAttendanceController::toResponse).toList()
        );
    }
}
