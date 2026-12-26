package com.sms.web.controller;

import com.sms.security.SessionKeys;
import com.sms.service.AuditService.Actor;
import com.sms.service.StudentService;
import com.sms.web.StudentMapper;
import com.sms.web.dto.ContactUpdateRequest;
import com.sms.web.dto.ProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * Student self-service endpoints (/api/v1/student/profile).
 * Identity always comes from the session attribute copied by AuthFilter.
 */
@RestController
@RequestMapping("/student/profile")
@Tag(name = "Student Profile")
public class StudentProfileController {

    private final StudentService studentService;

    public StudentProfileController(StudentService studentService) {
        this.studentService = Objects.requireNonNull(studentService, "studentService must not be null");
    }

    @GetMapping
    @Operation(summary = "Return the signed-in student's own profile")
    @ApiResponse(responseCode = "200", description = "Student profile")
    public ProfileResponse getProfile(HttpServletRequest request) {
        int studentId = (Integer) request.getAttribute(SessionKeys.USER_ID);
        return StudentMapper.toProfile(studentService.getOwnProfile(studentId));
    }

    @PatchMapping
    @Operation(summary = "Update only the signed-in student's mobile number and address")
    @ApiResponse(responseCode = "200", description = "Updated profile")
    @ApiResponse(responseCode = "400", description = "Validation error")
    public ProfileResponse updateContact(@Valid @RequestBody ContactUpdateRequest body,
                                         HttpServletRequest request) {
        int studentId = (Integer) request.getAttribute(SessionKeys.USER_ID);
        String username = (String) request.getAttribute(SessionKeys.USERNAME);
        return StudentMapper.toProfile(
                studentService.updateContact(new Actor(studentId, username), studentId, body.mobile(), body.address())
        );
    }
}
