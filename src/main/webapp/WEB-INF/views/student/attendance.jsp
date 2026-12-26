<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="My Attendance - CampusSMS" />
<c:set var="activeNav" value="attendance" />
<%@ include file="../common/header.jspf" %>

<div class="page-header">
    <div>
        <h1 class="page-title">My Attendance</h1>
        <p class="page-subtitle">Read-only subject-wise attendance summary and daily history.</p>
    </div>
    <a class="btn btn-ghost" href="${ctx}/student/dashboard">&larr; Dashboard</a>
</div>

<section class="stats-grid" aria-label="Attendance summary">
    <div class="stat-card">
        <div>
            <div class="stat-label">Overall %</div>
            <div class="stat-value"><c:out value="${overall.percentage}" />%</div>
        </div>
        <span class="stat-icon cyan" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
        </span>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Attended (P + L)</div>
            <div class="stat-value"><c:out value="${overall.present + overall.late}" /> / <c:out value="${overall.total}" /></div>
        </div>
        <span class="stat-icon emerald" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
        </span>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Absent</div>
            <div class="stat-value"><c:out value="${overall.absent}" /></div>
        </div>
        <span class="stat-icon indigo" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
        </span>
    </div>
</section>

<c:if test="${not empty bySubject}">
    <section class="card" style="margin-bottom: 1.25rem;">
        <h2 class="section-title">By Subject</h2>
        <div class="bar-chart">
            <c:forEach var="sub" items="${bySubject}">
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
    </section>
</c:if>

<section class="card">
    <form class="toolbar" method="get" action="${ctx}/student/attendance">
        <select class="form-control filter-select" name="subject" aria-label="Filter by subject">
            <option value="">All subjects</option>
            <c:forEach var="sub" items="${bySubject}">
                <option value="${fn:escapeXml(sub.label)}" <c:if test="${subject == sub.label}">selected</c:if>>
                    <c:out value="${sub.label}" />
                </option>
            </c:forEach>
        </select>
        <button type="submit" class="btn btn-primary">Filter</button>
        <c:if test="${not empty subject}">
            <a class="btn btn-ghost" href="${ctx}/student/attendance">Reset</a>
        </c:if>
    </form>

    <c:choose>
        <c:when test="${empty recordsByCourse}">
            <div class="empty-state">
                <h3>No attendance records yet</h3>
                <p>Entries marked by your administrator will appear here.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div style="display: flex; flex-direction: column; gap: 1rem;">
                <c:forEach var="courseEntry" items="${recordsByCourse}">
                    <details open style="border: 1px solid var(--border); border-radius: var(--radius); overflow: hidden;">
                        <summary style="cursor: pointer; list-style: none; padding: 0.85rem 1rem; background: var(--bg-elevated); display: flex; align-items: center; justify-content: space-between; gap: 1rem; flex-wrap: wrap;">
                            <div style="display: flex; align-items: center; gap: 0.65rem;">
                                <strong style="font-size: 0.98rem; color: var(--text);"><c:out value="${courseEntry.key}" /></strong>
                                <span class="badge badge-course"><c:out value="${fn:length(courseEntry.value)}" /> subject<c:if test="${fn:length(courseEntry.value) != 1}">s</c:if></span>
                            </div>
                        </summary>

                        <div style="padding: 1rem; display: flex; flex-direction: column; gap: 1rem;">
                            <c:forEach var="subjectEntry" items="${courseEntry.value}">
                                <div>
                                    <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 0.45rem;">
                                        <h3 style="font-size: 0.92rem; color: var(--text); margin: 0;"><c:out value="${subjectEntry.key}" /></h3>
                                        <span class="muted" style="font-size: 0.8rem;"><c:out value="${fn:length(subjectEntry.value)}" /> record<c:if test="${fn:length(subjectEntry.value) != 1}">s</c:if></span>
                                    </div>
                                    <div class="table-wrap table-responsive">
                                        <table>
                                            <thead>
                                                <tr>
                                                    <th>Date</th>
                                                    <th>Status</th>
                                                    <th>Remarks</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="rec" items="${subjectEntry.value}">
                                                    <tr>
                                                        <td data-label="Date"><c:out value="${rec.attendanceDate}" /></td>
                                                        <td data-label="Status">
                                                            <span class="badge ${rec.status == 'Present' ? 'alert-success' : (rec.status == 'Absent' ? 'alert-error' : 'badge-locked')}" style="padding: 0.18rem 0.55rem; margin: 0;">
                                                                <c:out value="${rec.status}" />
                                                            </span>
                                                        </td>
                                                        <td data-label="Remarks"><c:out value="${empty rec.remarks ? '—' : rec.remarks}" /></td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </details>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="../common/footer.jspf" %>
