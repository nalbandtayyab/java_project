<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Students - CampusSMS" />
<c:set var="activeNav" value="students" />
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
        <h1 class="page-title">Students</h1>
        <p class="page-subtitle"><c:out value="${totalCount}" /> total record<c:if test="${totalCount != 1}">s</c:if> matching current filters.</p>
    </div>
    <a class="btn btn-primary" href="${ctx}/admin/students/add">
        <svg class="icon icon-sm" viewBox="0 0 24 24"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
        Add Student
    </a>
</div>

<div class="card">
    <form class="toolbar" method="get" action="${ctx}/admin/students">
        <div class="search-wrap">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input type="search" class="form-control" name="q" placeholder="Search name, email, or course..."
                   value="${fn:escapeXml(q)}" aria-label="Search students">
        </div>

        <select class="form-control filter-select" name="course" aria-label="Filter by course">
            <option value="">All courses</option>
            <c:forEach var="cName" items="${courses}">
                <option value="${fn:escapeXml(cName)}" <c:if test="${course == cName}">selected</c:if>>
                    <c:out value="${cName}" />
                </option>
            </c:forEach>
        </select>

        <input type="hidden" name="sort" value="${fn:escapeXml(sort)}">
        <input type="hidden" name="dir" value="${fn:escapeXml(dir)}">

        <button type="submit" class="btn btn-primary">Apply</button>
        <c:if test="${not empty q or not empty course}">
            <a class="btn btn-ghost" href="${ctx}/admin/students">Reset</a>
        </c:if>
    </form>

    <c:choose>
        <c:when test="${empty students}">
            <div class="empty-state">
                <div class="empty-icon">
                    <svg class="icon icon-lg" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                </div>
                <h3>No students found</h3>
                <p>
                    <c:choose>
                        <c:when test="${not empty q or not empty course}">Try adjusting your search or course filter.</c:when>
                        <c:otherwise>Get started by adding your first student record.</c:otherwise>
                    </c:choose>
                </p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap table-responsive">
                <table>
                    <thead>
                        <tr>
                            <th>
                                <c:url var="sortIdUrl" value="/admin/students">
                                    <c:param name="q" value="${q}" />
                                    <c:param name="course" value="${course}" />
                                    <c:param name="sort" value="id" />
                                    <c:param name="dir" value="${sort == 'id' and dir == 'asc' ? 'desc' : 'asc'}" />
                                    <c:param name="page" value="1" />
                                </c:url>
                                <a class="sort-link ${sort == 'id' ? 'active' : ''}" href="${sortIdUrl}">
                                    ID<c:if test="${sort == 'id'}"> ${dir == 'asc' ? '↑' : '↓'}</c:if>
                                </a>
                            </th>
                            <th>
                                <c:url var="sortNameUrl" value="/admin/students">
                                    <c:param name="q" value="${q}" />
                                    <c:param name="course" value="${course}" />
                                    <c:param name="sort" value="name" />
                                    <c:param name="dir" value="${sort == 'name' and dir == 'asc' ? 'desc' : 'asc'}" />
                                    <c:param name="page" value="1" />
                                </c:url>
                                <a class="sort-link ${sort == 'name' ? 'active' : ''}" href="${sortNameUrl}">
                                    Student<c:if test="${sort == 'name'}"> ${dir == 'asc' ? '↑' : '↓'}</c:if>
                                </a>
                            </th>
                            <th>
                                <c:url var="sortCourseUrl" value="/admin/students">
                                    <c:param name="q" value="${q}" />
                                    <c:param name="course" value="${course}" />
                                    <c:param name="sort" value="course" />
                                    <c:param name="dir" value="${sort == 'course' and dir == 'asc' ? 'desc' : 'asc'}" />
                                    <c:param name="page" value="1" />
                                </c:url>
                                <a class="sort-link ${sort == 'course' ? 'active' : ''}" href="${sortCourseUrl}">
                                    Course<c:if test="${sort == 'course'}"> ${dir == 'asc' ? '↑' : '↓'}</c:if>
                                </a>
                            </th>
                            <th>Gender</th>
                            <th>
                                <c:url var="sortEmailUrl" value="/admin/students">
                                    <c:param name="q" value="${q}" />
                                    <c:param name="course" value="${course}" />
                                    <c:param name="sort" value="email" />
                                    <c:param name="dir" value="${sort == 'email' and dir == 'asc' ? 'desc' : 'asc'}" />
                                    <c:param name="page" value="1" />
                                </c:url>
                                <a class="sort-link ${sort == 'email' ? 'active' : ''}" href="${sortEmailUrl}">
                                    Email<c:if test="${sort == 'email'}"> ${dir == 'asc' ? '↑' : '↓'}</c:if>
                                </a>
                            </th>
                            <th>Mobile</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="student" items="${students}">
                            <tr>
                                <td data-label="ID">#<c:out value="${student.studentId}" /></td>
                                <td data-label="Student">
                                    <div class="student-cell">
                                        <span class="avatar avatar-sm"><c:out value="${student.initials}" /></span>
                                        <div>
                                            <div class="student-cell-name"><c:out value="${student.name}" /></div>
                                            <div class="student-cell-sub">@<c:out value="${student.username}" /></div>
                                        </div>
                                    </div>
                                </td>
                                <td data-label="Course"><span class="badge badge-course"><c:out value="${student.course}" /></span></td>
                                <td data-label="Gender">
                                    <span class="badge badge-gender-${fn:toLowerCase(student.gender)}"><c:out value="${student.gender}" /></span>
                                </td>
                                <td data-label="Email"><c:out value="${student.email}" /></td>
                                <td data-label="Mobile"><c:out value="${student.mobile}" /></td>
                                <td data-label="Actions">
                                    <div class="table-actions">
                                        <a class="btn btn-sm btn-icon btn-ghost" href="${ctx}/admin/students/${student.studentId}"
                                           title="View details" aria-label="View ${fn:escapeXml(student.name)}">
                                            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                                        </a>
                                        <a class="btn btn-sm btn-icon btn-ghost" href="${ctx}/admin/students/${student.studentId}/edit"
                                           title="Edit student" aria-label="Edit ${fn:escapeXml(student.name)}">
                                            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
                                        </a>
                                        <button type="button" class="btn btn-sm btn-icon btn-danger"
                                                title="Delete student" aria-label="Delete ${fn:escapeXml(student.name)}"
                                                data-delete-open
                                                data-delete-url="${ctx}/admin/students/${student.studentId}/delete"
                                                data-delete-name="${fn:escapeXml(student.name)}">
                                            <svg class="icon icon-sm" viewBox="0 0 24 24"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="pagination-bar">
                <span>Showing <c:out value="${startItem}" />&ndash;<c:out value="${endItem}" /> of <c:out value="${totalCount}" /></span>

                <nav class="pagination" aria-label="Pagination">
                    <c:url var="prevUrl" value="/admin/students">
                        <c:param name="q" value="${q}" />
                        <c:param name="course" value="${course}" />
                        <c:param name="sort" value="${sort}" />
                        <c:param name="dir" value="${dir}" />
                        <c:param name="page" value="${page - 1}" />
                    </c:url>
                    <a class="page-btn ${page <= 1 ? 'disabled' : ''}" href="${prevUrl}" aria-label="Previous page">&lsaquo;</a>

                    <c:forEach begin="1" end="${totalPages}" var="p">
                        <c:url var="pageUrl" value="/admin/students">
                            <c:param name="q" value="${q}" />
                            <c:param name="course" value="${course}" />
                            <c:param name="sort" value="${sort}" />
                            <c:param name="dir" value="${dir}" />
                            <c:param name="page" value="${p}" />
                        </c:url>
                        <a class="page-btn ${p == page ? 'active' : ''}" href="${pageUrl}"><c:out value="${p}" /></a>
                    </c:forEach>

                    <c:url var="nextUrl" value="/admin/students">
                        <c:param name="q" value="${q}" />
                        <c:param name="course" value="${course}" />
                        <c:param name="sort" value="${sort}" />
                        <c:param name="dir" value="${dir}" />
                        <c:param name="page" value="${page + 1}" />
                    </c:url>
                    <a class="page-btn ${page >= totalPages ? 'disabled' : ''}" href="${nextUrl}" aria-label="Next page">&rsaquo;</a>
                </nav>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- Styled Delete Confirmation Modal -->
<div class="modal-backdrop" id="deleteModal" role="dialog" aria-modal="true" aria-labelledby="deleteModalTitle">
    <div class="modal">
        <div class="modal-icon" aria-hidden="true">
            <svg class="icon icon-lg" viewBox="0 0 24 24"><path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>
        </div>
        <h2 class="modal-title" id="deleteModalTitle">Delete student record?</h2>
        <p class="modal-body">
            You are about to permanently remove <strong id="deleteModalName">this student</strong>.
            This action cannot be undone.
        </p>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" data-modal-close>Cancel</button>
            <form id="deleteModalForm" method="post" action="${ctx}/admin/students">
                <%@ include file="../common/csrf.jspf" %>
                <button type="submit" class="btn btn-danger-solid">Delete</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="../common/footer.jspf" %>
