<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Student Dashboard - CampusSMS" />
<c:set var="activeNav" value="dashboard" />
<%@ include file="../common/header.jspf" %>

<section class="welcome-banner">
    <div class="profile-identity">
        <span class="avatar avatar-lg"><c:out value="${student.initials}" /></span>
        <div>
            <h1 class="page-title">Welcome back, <c:out value="${student.name}" /></h1>
            <p class="page-subtitle">
                @<c:out value="${sessionScope.username}" />
                &middot;
                <span class="badge badge-course"><c:out value="${student.course}" /></span>
            </p>
        </div>
    </div>
    <div class="actions">
        <a class="btn" href="${ctx}/student/attendance">My Attendance</a>
        <a class="btn" href="${ctx}/student/profile">View Profile</a>
        <a class="btn btn-primary" href="${ctx}/student/profile/edit">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
            Edit Contact Details
        </a>
    </div>
</section>

<section class="stats-grid" aria-label="Attendance overview">
    <div class="stat-card">
        <div>
            <div class="stat-label">Overall Attendance</div>
            <div class="stat-value"><c:out value="${attendanceOverall.percentage}" />%</div>
        </div>
        <span class="stat-icon cyan" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
        </span>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Attended (P + L)</div>
            <div class="stat-value"><c:out value="${attendanceOverall.present + attendanceOverall.late}" /> / <c:out value="${attendanceOverall.total}" /></div>
        </div>
        <span class="stat-icon emerald" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
        </span>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Absent</div>
            <div class="stat-value"><c:out value="${attendanceOverall.absent}" /></div>
        </div>
        <span class="stat-icon indigo" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
        </span>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Attendance graph">
    <div class="page-header" style="margin-bottom: 0.9rem;">
        <h2 class="section-title" style="margin-bottom: 0;">Attendance Graph (By Subject)</h2>
        <a class="btn btn-ghost btn-sm" href="${ctx}/student/attendance">View Full History &rarr;</a>
    </div>
    <c:choose>
        <c:when test="${empty attendanceBySubject}">
            <p class="muted">No attendance records yet. Entries marked by your admin will show here.</p>
        </c:when>
        <c:otherwise>
            <div class="bar-chart">
                <c:forEach var="sub" items="${attendanceBySubject}">
                    <div class="bar-row">
                        <div class="bar-meta">
                            <span class="bar-label"><c:out value="${sub.label}" /></span>
                            <span class="bar-count">
                                <c:out value="${sub.present}" />P / <c:out value="${sub.late}" />L / <c:out value="${sub.absent}" />A
                                &middot; <strong><c:out value="${sub.percentage}" />%</strong>
                            </span>
                        </div>
                        <div class="bar-track">
                            <div class="bar-fill" style="width: ${sub.percentage}%;"></div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <h2 class="section-title">Profile Summary</h2>
    <div class="detail-grid">
        <div class="detail-item">
            <span class="detail-label">Student ID</span>
            <span class="detail-value">#<c:out value="${student.studentId}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">Email</span>
            <span class="detail-value"><c:out value="${student.email}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">Mobile</span>
            <span class="detail-value"><c:out value="${student.mobile}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">Gender</span>
            <span class="detail-value">
                <span class="badge badge-gender-${fn:toLowerCase(student.gender)}"><c:out value="${student.gender}" /></span>
            </span>
        </div>
        <div class="detail-item col-span-2">
            <span class="detail-label">Address</span>
            <span class="detail-value"><c:out value="${student.address}" /></span>
        </div>
    </div>
</section>

<%@ include file="../common/footer.jspf" %>
