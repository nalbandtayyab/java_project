<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Mark Attendance - CampusSMS" />
<c:set var="activeNav" value="attendance" />
<%@ include file="../common/header.jspf" %>

<div class="page-header">
    <div>
        <h1 class="page-title">Mark Attendance</h1>
        <p class="page-subtitle">Choose a date and subject, then mark each student. Existing entries are updated.</p>
    </div>
    <a class="btn btn-ghost" href="${ctx}/admin/attendance">&larr; Back to Attendance</a>
</div>

<c:if test="${not empty errorMessage}">
    <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
</c:if>

<div class="card">
    <form method="get" action="${ctx}/admin/attendance/mark" class="toolbar" style="margin-bottom: 1.5rem;">
        <input type="date" class="form-control" name="date" required value="${fn:escapeXml(targetDate)}"
               aria-label="Attendance date" style="width: auto; min-width: 170px;">
        <select class="form-control filter-select" name="course" aria-label="Filter sheet by course">
            <option value="">All courses</option>
            <c:forEach var="cName" items="${courses}">
                <option value="${fn:escapeXml(cName)}" <c:if test="${course == cName}">selected</c:if>>
                    <c:out value="${cName}" />
                </option>
            </c:forEach>
        </select>
        <input type="text" class="form-control" name="subject" list="subject-suggestions" required
               placeholder="Subject (e.g. Data Structures)" value="${fn:escapeXml(subject)}"
               aria-label="Subject" style="flex: 1; min-width: 220px;">
        <datalist id="subject-suggestions">
            <c:forEach var="sub" items="${subjects}">
                <option value="${fn:escapeXml(sub)}"></option>
            </c:forEach>
        </datalist>
        <button type="submit" class="btn">Load Sheet</button>
    </form>

    <form method="post" action="${ctx}/admin/attendance/mark">
        <%@ include file="../common/csrf.jspf" %>
        <input type="hidden" name="date" value="${fn:escapeXml(targetDate)}">
        <input type="hidden" name="course" value="${fn:escapeXml(course)}">

        <div class="form-group" style="max-width: 360px; margin-bottom: 1.1rem;">
            <label class="form-label" for="save-subject">Subject</label>
            <input type="text" id="save-subject" name="subject" list="subject-suggestions" required
                   maxlength="100" placeholder="e.g. Data Structures" value="${fn:escapeXml(subject)}">
        </div>

        <c:choose>
            <c:when test="${empty students}">
                <p class="muted">No students available. Add students first.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap table-responsive">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Student</th>
                                <th>Course</th>
                                <th>Status</th>
                                <th>Remarks</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="student" items="${students}">
                                <c:set var="existing" value="${existingMap[student.studentId]}" />
                                <c:set var="curStatus" value="${empty existing ? 'Present' : existing.status}" />
                                <tr>
                                    <td data-label="ID">#<c:out value="${student.studentId}" /></td>
                                    <td data-label="Student">
                                        <input type="hidden" name="studentIds" value="${student.studentId}">
                                        <div class="student-cell-name"><c:out value="${student.name}" /></div>
                                    </td>
                                    <td data-label="Course"><span class="badge badge-course"><c:out value="${student.course}" /></span></td>
                                    <td data-label="Status">
                                        <select name="status_${student.studentId}" class="form-control" style="min-width: 120px;">
                                            <option value="Present" <c:if test="${curStatus == 'Present'}">selected</c:if>>Present</option>
                                            <option value="Absent" <c:if test="${curStatus == 'Absent'}">selected</c:if>>Absent</option>
                                            <option value="Late" <c:if test="${curStatus == 'Late'}">selected</c:if>>Late</option>
                                        </select>
                                    </td>
                                    <td data-label="Remarks">
                                        <input type="text" name="remarks_${student.studentId}" class="form-control"
                                               maxlength="255" placeholder="Optional note"
                                               value="${fn:escapeXml(empty existing ? '' : existing.remarks)}">
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <div class="actions" style="margin-top: 1.5rem; justify-content: flex-end;">
                    <a class="btn" href="${ctx}/admin/attendance">Cancel</a>
                    <button type="submit" class="btn btn-primary">Save Attendance</button>
                </div>
            </c:otherwise>
        </c:choose>
    </form>
</div>

<%@ include file="../common/footer.jspf" %>
