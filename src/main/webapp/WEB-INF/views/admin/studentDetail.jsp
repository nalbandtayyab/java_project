<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Student Details - CampusSMS" />
<c:set var="activeNav" value="students" />
<%@ include file="../common/header.jspf" %>

<div class="page-header">
    <div>
        <h1 class="page-title">Student Details</h1>
        <p class="page-subtitle">Read-only view of student #<c:out value="${student.studentId}" />.</p>
    </div>
    <div class="actions">
        <a class="btn btn-ghost" href="${ctx}/admin/students">&larr; Back to list</a>
        <a class="btn btn-primary" href="${ctx}/admin/students/${student.studentId}/edit">
            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
            Edit Student
        </a>
    </div>
</div>

<div class="card card-narrow" style="margin: 0;">
    <div class="profile-header">
        <div class="profile-identity">
            <span class="avatar avatar-lg"><c:out value="${student.initials}" /></span>
            <div>
                <div class="profile-name"><c:out value="${student.name}" /></div>
                <div class="profile-meta">
                    <span class="badge badge-course"><c:out value="${student.course}" /></span>
                    <span class="badge badge-gender-${fn:toLowerCase(student.gender)}"><c:out value="${student.gender}" /></span>
                    <span class="muted">@<c:out value="${student.username}" /></span>
                </div>
            </div>
        </div>
    </div>

    <div class="form-section" style="border-top: none; padding-top: 0; margin-top: 0;">
        <h2 class="form-section-title">Personal &amp; Contact</h2>
        <div class="detail-grid">
            <div class="detail-item">
                <span class="detail-label">Student ID</span>
                <span class="detail-value">#<c:out value="${student.studentId}" /></span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Age</span>
                <span class="detail-value"><c:out value="${student.age}" /></span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Email</span>
                <span class="detail-value"><c:out value="${student.email}" /></span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Mobile</span>
                <span class="detail-value"><c:out value="${student.mobile}" /></span>
            </div>
            <div class="detail-item col-span-2">
                <span class="detail-label">Address</span>
                <span class="detail-value"><c:out value="${student.address}" /></span>
            </div>
        </div>
    </div>

    <div class="form-section">
        <h2 class="form-section-title">Academic &amp; Account</h2>
        <div class="detail-grid">
            <div class="detail-item">
                <span class="detail-label">Course</span>
                <span class="detail-value"><c:out value="${student.course}" /></span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Username</span>
                <span class="detail-value">@<c:out value="${student.username}" /></span>
            </div>
        </div>
    </div>
</div>

<%@ include file="../common/footer.jspf" %>
