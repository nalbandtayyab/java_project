package com.sms.web.controller;

import com.sms.domain.PageRequest;
import com.sms.domain.PageResult;
import com.sms.domain.SortDir;
import com.sms.domain.SortField;
import com.sms.domain.Student;
import com.sms.security.SessionKeys;
import com.sms.service.AuditService.Actor;
import com.sms.service.StudentService;
import com.sms.web.StudentMapper;
import com.sms.web.dto.PageResponse;
import com.sms.web.dto.StudentCreateRequest;
import com.sms.web.dto.StudentResponse;
import com.sms.web.dto.StudentSummary;
import com.sms.web.dto.StudentUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Objects;

/**
 * Admin CRUD endpoints under /api/v1/admin/students (relative to DispatcherServlet).
 */
@RestController
@RequestMapping("/admin/students")
@Tag(name = "Admin Students")
public class AdminStudentController {

    private final StudentService studentService;

    public AdminStudentController(StudentService studentService) {
        this.studentService = Objects.requireNonNull(studentService, "studentService must not be null");
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate students")
    @ApiResponse(responseCode = "200", description = "Paginated student list")
    public PageResponse<StudentSummary> list(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "course", required = false) String course,
            @RequestParam(name = "sort", defaultValue = "createdAt") String sort,
            @RequestParam(name = "dir", defaultValue = "desc") String dir,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        PageRequest pageRequest = new PageRequest(
                page, size, q, course, SortField.fromParam(sort), SortDir.fromParam(dir));
        PageResult<Student> result = studentService.adminSearch(pageRequest);
        List<StudentSummary> items = result.getItems().stream()
                .map(StudentMapper::toSummary)
                .toList();
        return new PageResponse<>(items, result.getPage(), result.getSize(), result.getTotal(), result.getTotalPages());
    }

    @PostMapping
    @Operation(summary = "Create a new student record")
    @ApiResponse(responseCode = "201", description = "Student created")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "409", description = "Duplicate username or email")
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentCreateRequest body,
                                                  HttpServletRequest request) {
        Student created = studentService.adminCreate(actorFrom(request), StudentMapper.toCommand(body));
        URI location = URI.create("/api/v1/admin/students/" + created.getStudentId());
        return ResponseEntity.created(location).body(StudentMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single student record by ID")
    @ApiResponse(responseCode = "200", description = "Student details")
    @ApiResponse(responseCode = "404", description = "Student not found")
    public StudentResponse getById(@PathVariable("id") int id) {
        return StudentMapper.toResponse(studentService.adminGet(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student record (blank password keeps existing hash)")
    @ApiResponse(responseCode = "200", description = "Student updated")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @ApiResponse(responseCode = "409", description = "Duplicate username or email")
    public StudentResponse update(@PathVariable("id") int id,
                                  @Valid @RequestBody StudentUpdateRequest body,
                                  HttpServletRequest request) {
        Student updated = studentService.adminUpdate(actorFrom(request), id, StudentMapper.toCommand(body));
        return StudentMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student record by ID")
    @ApiResponse(responseCode = "204", description = "Student deleted")
    @ApiResponse(responseCode = "404", description = "Student not found")
    public ResponseEntity<Void> delete(@PathVariable("id") int id, HttpServletRequest request) {
        studentService.adminDelete(actorFrom(request), id);
        return ResponseEntity.noContent().build();
    }

    private Actor actorFrom(HttpServletRequest request) {
        int id = (Integer) request.getAttribute(SessionKeys.USER_ID);
        String username = (String) request.getAttribute(SessionKeys.USERNAME);
        return new Actor(id, username);
    }
}
