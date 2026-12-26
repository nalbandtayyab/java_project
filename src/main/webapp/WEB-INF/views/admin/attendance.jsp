<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Attendance - CampusSMS" />
<c:set var="activeNav" value="attendance" />
<%@ include file="../common/header.jspf" %>

<c:if test="${not empty successMessage}">
    <div class="toast-container">
        <div class="toast" role="status" data-toast>
            <svg class="icon toast-icon" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
            <span><c:out value="${successMessage}" /></span>
            <button type="button" class="toast-close" data-toast-close aria-label="Dismiss notification">
                <svg class="icon icon-sm" viewBox="0 0 24 24"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
            </button>
        </div>
    </div>
</c:if>

<div class="page-header">
    <div>
        <h1 class="page-title">Attendance</h1>
        <p class="page-subtitle">Subject-wise daily records and student attendance percentages.</p>
    </div>
    <a class="btn btn-primary" href="${ctx}/admin/attendance/mark">
        <svg class="icon icon-sm" viewBox="0 0 24 24"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
        Mark Attendance
    </a>
</div>

<section class="stats-grid" aria-label="Attendance summary">
    <div class="stat-card">
        <div>
            <div class="stat-label">Overall Attendance</div>
            <div class="stat-value"><c:out value="${overall.percentage}" />%</div>
        </div>
        <span class="stat-icon cyan" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
        </span>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Present / Late</div>
            <div class="stat-value"><c:out value="${overall.present + overall.late}" /></div>
        </div>
        <span class="stat-icon emerald" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
        </span>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Absent Entries</div>
            <div class="stat-value"><c:out value="${overall.absent}" /></div>
        </div>
        <span class="stat-icon indigo" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
        </span>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Courses and enrolled students">
    <div class="page-header" style="margin-bottom: 0.9rem;">
        <h2 class="section-title" style="margin-bottom: 0;">Courses &amp; Students</h2>
        <c:if test="${not empty course}">
            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/attendance">Show all courses</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty studentsByCourse}">
            <p class="muted">No courses or students found.</p>
        </c:when>
        <c:otherwise>
            <div style="display: flex; flex-direction: column; gap: 0.85rem;">
                <c:forEach var="courseEntry" items="${studentsByCourse}">
                    <details open style="border: 1px solid var(--border); border-radius: var(--radius); overflow: hidden;">
                        <summary style="cursor: pointer; list-style: none; padding: 0.85rem 1rem; background: var(--bg-elevated); display: flex; align-items: center; justify-content: space-between; gap: 1rem; flex-wrap: wrap;">
                            <div style="display: flex; align-items: center; gap: 0.65rem;">
                                <strong style="font-size: 0.98rem; color: var(--text);"><c:out value="${courseEntry.key}" /></strong>
                                <span class="badge badge-course"><c:out value="${fn:length(courseEntry.value)}" /> student<c:if test="${fn:length(courseEntry.value) != 1}">s</c:if></span>
                            </div>
                            <c:url var="markCourseUrl" value="/admin/attendance/mark">
                                <c:param name="course" value="${courseEntry.key}" />
                            </c:url>
                            <a class="btn btn-sm btn-primary" href="${markCourseUrl}">Mark attendance</a>
                        </summary>

                        <div class="table-wrap table-responsive" style="border: none; border-radius: 0;">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Student Name</th>
                                        <th>Present</th>
                                        <th>Late</th>
                                        <th>Absent</th>
                                        <th>Total</th>
                                        <th>Attendance %</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="stu" items="${courseEntry.value}">
                                        <tr>
                                            <td data-label="Student Name">
                                                <a href="${ctx}/admin/students/${stu.studentId}" class="student-cell-name" style="color: inherit;">
                                                    <c:out value="${stu.label}" />
                                                </a>
                                            </td>
                                            <td data-label="Present"><c:out value="${stu.present}" /></td>
                                            <td data-label="Late"><c:out value="${stu.late}" /></td>
                                            <td data-label="Absent"><c:out value="${stu.absent}" /></td>
                                            <td data-label="Total"><c:out value="${stu.total}" /></td>
                                            <td data-label="Attendance %">
                                                <div style="display: flex; align-items: center; gap: 0.6rem;">
                                                    <div class="bar-track" style="width: 110px;">
                                                        <div class="bar-fill" style="width: ${stu.percentage}%;"></div>
                                                    </div>
                                                    <strong><c:out value="${stu.percentage}" />%</strong>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </details>
                </c:forEach>
            </div>
            <p class="form-hint" style="margin-top: 0.75rem;">Click any course header to expand or collapse its student list. Percentage counts Present and Late as attended.</p>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <form class="toolbar" method="get" action="${ctx}/admin/attendance">
        <input type="date" class="form-control" name="date" value="${fn:escapeXml(date)}"
               aria-label="Filter by date" style="width: auto; min-width: 170px;">

        <select class="form-control filter-select" name="subject" aria-label="Filter by subject">
            <option value="">All subjects</option>
            <c:forEach var="sub" items="${subjects}">
                <option value="${fn:escapeXml(sub)}" <c:if test="${subject == sub}">selected</c:if>>
                    <c:out value="${sub}" />
                </option>
            </c:forEach>
        </select>

        <select class="form-control filter-select" name="course" aria-label="Filter by course">
            <option value="">All courses</option>
            <c:forEach var="cName" items="${courses}">
                <option value="${fn:escapeXml(cName)}" <c:if test="${course == cName}">selected</c:if>>
                    <c:out value="${cName}" />
                </option>
            </c:forEach>
        </select>

        <button type="submit" class="btn btn-primary">Filter</button>
        <c:if test="${not empty date or not empty subject or not empty course}">
            <a class="btn btn-ghost" href="${ctx}/admin/attendance">Reset</a>
        </c:if>
    </form>

    <c:choose>
        <c:when test="${empty records}">
            <div class="empty-state">
                <h3>No attendance records found</h3>
                <p>Mark attendance for a date and subject to see entries here.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap table-responsive">
                <table>
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Subject</th>
                            <th>Student</th>
                            <th>Course</th>
                            <th>Status</th>
                            <th>Remarks</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rec" items="${records}">
                            <tr>
                                <td data-label="Date"><c:out value="${rec.attendanceDate}" /></td>
                                <td data-label="Subject"><c:out value="${rec.subject}" /></td>
                                <td data-label="Student"><c:out value="${rec.studentName}" /></td>
                                <td data-label="Course"><span class="badge badge-course"><c:out value="${rec.studentCourse}" /></span></td>
                                <td data-label="Status">
                                    <span class="badge ${rec.status == 'Present' ? 'alert-success' : (rec.status == 'Absent' ? 'alert-error' : 'badge-locked')}" style="padding: 0.18rem 0.55rem; margin: 0;">
                                        <c:out value="${rec.status}" />
                                    </span>
                                </td>
                                <td data-label="Remarks"><c:out value="${empty rec.remarks ? '—' : rec.remarks}" /></td>
                                <td data-label="Action">
                                    <button type="button" class="btn btn-sm btn-icon btn-danger"
                                            title="Delete entry" aria-label="Delete attendance entry"
                                            data-delete-open
                                            data-delete-url="${ctx}/admin/attendance/${rec.attendanceId}/delete"
                                            data-delete-name="${fn:escapeXml(rec.studentName)} (${fn:escapeXml(rec.subject)})">
                                        <svg class="icon icon-sm" viewBox="0 0 24 24"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/></svg>
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<div class="modal-backdrop" id="deleteModal" role="dialog" aria-modal="true" aria-labelledby="deleteModalTitle">
    <div class="modal">
        <div class="modal-icon" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>
        </div>
        <h2 class="modal-title" id="deleteModalTitle">Delete attendance entry?</h2>
        <p class="modal-body">Remove record for <strong id="deleteModalName">this entry</strong>?</p>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" data-modal-close>Cancel</button>
            <form id="deleteModalForm" method="post" action="${ctx}/admin/attendance">
                <%@ include file="../common/csrf.jspf" %>
                <button type="submit" class="btn btn-danger-solid">Delete</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="../common/footer.jspf" %>
