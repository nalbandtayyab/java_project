package com.sms.web.controller;

import com.sms.service.StatsService;
import com.sms.service.StatsService.DashboardSnapshot;
import com.sms.web.StudentMapper;
import com.sms.web.dto.StatsResponse;
import com.sms.web.dto.StatsResponse.CourseCount;
import com.sms.web.dto.StatsResponse.GenderCount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * Admin enrollment dashboard statistics endpoint (/api/v1/admin/stats).
 */
@RestController
@RequestMapping("/admin/stats")
@Tag(name = "Admin Stats")
public class AdminStatsController {

    private final StatsService statsService;

    public AdminStatsController(StatsService statsService) {
        this.statsService = Objects.requireNonNull(statsService, "statsService must not be null");
    }

    @GetMapping
    @Operation(summary = "Return dashboard counts, course/gender breakdowns, courses list, and recent students")
    @ApiResponse(responseCode = "200", description = "Dashboard statistics")
    public StatsResponse getStats() {
        DashboardSnapshot snapshot = statsService.getDashboardSnapshot();
        List<CourseCount> byCourse = snapshot.byCourse().entrySet().stream()
                .map(e -> new CourseCount(e.getKey(), e.getValue()))
                .toList();
        List<GenderCount> byGender = snapshot.byGender().entrySet().stream()
                .map(e -> new GenderCount(e.getKey(), e.getValue()))
                .toList();
        return new StatsResponse(
                snapshot.totalStudents(),
                snapshot.totalCourses(),
                snapshot.newestRegistration(),
                byCourse,
                byGender,
                statsService.getDistinctCourses(),
                snapshot.recentStudents().stream().map(StudentMapper::toSummary).toList()
        );
    }
}
