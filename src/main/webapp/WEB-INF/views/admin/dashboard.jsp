<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Admin Dashboard - CampusSMS" />
<c:set var="activeNav" value="dashboard" />
<%@ include file="../common/header.jspf" %>

<div class="page-header">
    <div>
        <h1 class="page-title">Dashboard</h1>
        <p class="page-subtitle">Overview of enrolled students and programs.</p>
    </div>
    <div class="actions">
        <a class="btn" href="${ctx}/admin/students">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
            Directory
        </a>
        <a class="btn btn-primary" href="${ctx}/admin/students/add">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            Add Student
        </a>
    </div>
</div>

<section class="stats-grid" aria-label="Key metrics">
    <div class="stat-card">
        <div>
            <div class="stat-label">Total Students</div>
            <div class="stat-value"><c:out value="${totalStudents}" /></div>
        </div>
        <span class="stat-icon indigo" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
        </span>
    </div>

    <div class="stat-card">
        <div>
            <div class="stat-label">Active Courses</div>
            <div class="stat-value"><c:out value="${totalCourses}" /></div>
        </div>
        <span class="stat-icon cyan" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M22 10 12 5 2 10l10 5 10-5Z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
        </span>
    </div>

    <div class="stat-card">
        <div>
            <div class="stat-label">Overall Attendance</div>
            <div class="stat-value"><c:out value="${attendanceOverall.percentage}" />%</div>
        </div>
        <span class="stat-icon emerald" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
        </span>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Attendance graph">
    <div class="page-header" style="margin-bottom: 0.9rem;">
        <h2 class="section-title" style="margin-bottom: 0;">Attendance Graph (By Course)</h2>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/attendance">Open Attendance &rarr;</a>
    </div>
    <c:choose>
        <c:when test="${empty attendanceByCourse}">
            <p class="muted">No attendance records yet.</p>
        </c:when>
        <c:otherwise>
            <div class="bar-chart">
                <c:forEach var="entry" items="${attendanceByCourse}">
                    <div class="bar-row">
                        <div class="bar-meta">
                            <span class="bar-label"><c:out value="${entry.label}" /></span>
                            <span class="bar-count">
                                <c:out value="${entry.present}" />P / <c:out value="${entry.late}" />L / <c:out value="${entry.absent}" />A
                                &middot; <strong><c:out value="${entry.percentage}" />%</strong>
                            </span>
                        </div>
                        <div class="bar-track">
                            <div class="bar-fill" style="width: ${entry.percentage}%;"></div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="charts-grid" aria-label="Enrollment breakdown">
    <div class="card">
        <h2 class="section-title">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>
            Students per Course
        </h2>
        <c:choose>
            <c:when test="${empty courseCounts}">
                <p class="muted">No enrollment data yet.</p>
            </c:when>
            <c:otherwise>
                <div class="bar-chart">
                    <c:forEach var="entry" items="${courseCounts}">
                        <c:set var="pct" value="${maxCourseCount > 0 ? (entry.value * 100) / maxCourseCount : 0}" />
                        <div class="bar-row">
                            <div class="bar-meta">
                                <span class="bar-label"><c:out value="${entry.key}" /></span>
                                <span class="bar-count"><c:out value="${entry.value}" /></span>
                            </div>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${pct}%;"></div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2 class="section-title">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 2a10 10 0 0 1 10 10h-10z"/></svg>
            Gender Split
        </h2>
        <c:choose>
            <c:when test="${empty genderCounts}">
                <p class="muted">No student records yet.</p>
            </c:when>
            <c:otherwise>
                <div class="bar-chart">
                    <c:forEach var="entry" items="${genderCounts}">
                        <c:set var="gpct" value="${totalStudents > 0 ? (entry.value * 100) / totalStudents : 0}" />
                        <c:set var="gclass" value="${entry.key == 'Female' ? 'gender-female' : (entry.key == 'Other' ? 'gender-other' : '')}" />
                        <div class="bar-row">
                            <div class="bar-meta">
                                <span class="bar-label"><c:out value="${entry.key}" /></span>
                                <span class="bar-count"><c:out value="${entry.value}" /></span>
                            </div>
                            <div class="bar-track">
                                <div class="bar-fill ${gclass}" style="width: ${gpct}%;"></div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<section class="card">
    <div class="page-header" style="margin-bottom: 1rem;">
        <h2 class="section-title" style="margin-bottom: 0;">Recent Registrations</h2>
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/students">View all &rarr;</a>
    </div>

    <c:choose>
        <c:when test="${empty recentStudents}">
            <div class="empty-state">
                <div class="empty-icon">
                    <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
                </div>
                <h3>No students yet</h3>
                <p>Add your first student to populate the dashboard.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap table-responsive">
                <table>
                    <thead>
                        <tr>
                            <th>Student</th>
                            <th>Course</th>
                            <th>Gender</th>
                            <th>Mobile</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="student" items="${recentStudents}">
                            <tr>
                                <td data-label="Student">
                                    <div class="student-cell">
                                        <span class="avatar avatar-sm"><c:out value="${student.initials}" /></span>
                                        <div>
                                            <div class="student-cell-name"><c:out value="${student.name}" /></div>
                                            <div class="student-cell-sub"><c:out value="${student.email}" /></div>
                                        </div>
                                    </div>
                                </td>
                                <td data-label="Course"><span class="badge badge-course"><c:out value="${student.course}" /></span></td>
                                <td data-label="Gender">
                                    <span class="badge badge-gender-${fn:toLowerCase(student.gender)}"><c:out value="${student.gender}" /></span>
                                </td>
                                <td data-label="Mobile"><c:out value="${student.mobile}" /></td>
                                <td data-label="Action">
                                    <a class="btn btn-sm btn-ghost" href="${ctx}/admin/students/${student.studentId}">View</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="../common/footer.jspf" %>
