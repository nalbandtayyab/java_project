package com.sms.service;

import com.sms.dao.StudentDao;
import com.sms.domain.Student;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Computes dashboard metrics and enrollment breakdowns for admin overview.
 */
public class StatsService {

    public record DashboardSnapshot(
            int totalStudents,
            int totalCourses,
            OffsetDateTime newestRegistration,
            Map<String, Integer> byCourse,
            Map<String, Integer> byGender,
            List<Student> recentStudents
    ) {}

    private final StudentDao studentDao;

    public StatsService(StudentDao studentDao) {
        this.studentDao = Objects.requireNonNull(studentDao, "studentDao must not be null");
    }

    public DashboardSnapshot getDashboardSnapshot() {
        int totalStudents = studentDao.countAll();
        Map<String, Integer> byCourse = studentDao.countByCourse();
        Map<String, Integer> byGender = studentDao.countByGender();
        List<Student> recent = studentDao.findRecent(5);
        OffsetDateTime newest = studentDao.latestCreatedAt().orElse(null);

        return new DashboardSnapshot(
                totalStudents,
                byCourse.size(),
                newest,
                byCourse,
                byGender,
                recent
        );
    }

    public List<String> getDistinctCourses() {
        return studentDao.distinctCourses();
    }
}
