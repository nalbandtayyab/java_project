<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="pageTitle" value="Edit Contact Details - CampusSMS" />
<c:set var="activeNav" value="profile" />
<%@ include file="../common/header.jspf" %>

<div class="page-header">
    <div>
        <h1 class="page-title">Edit Contact Details</h1>
        <p class="page-subtitle">Update your mobile number or address below.</p>
    </div>
    <a class="btn btn-ghost" href="${ctx}/student/profile">&larr; Back to profile</a>
</div>

<div class="card card-narrow">
    <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.75rem;">
        <span class="form-section-title" style="margin: 0; color: var(--muted);">Locked Record Fields</span>
        <span class="badge badge-locked">
            <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 13px; height: 13px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
            Contact admin to change
        </span>
    </div>

    <div class="locked-grid">
        <div class="detail-item">
            <span class="detail-label">
                <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 12px; height: 12px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                Name
            </span>
            <span class="detail-value muted"><c:out value="${student.name}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">
                <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 12px; height: 12px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                Student ID
            </span>
            <span class="detail-value muted">#<c:out value="${student.studentId}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">
                <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 12px; height: 12px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                Course
            </span>
            <span class="detail-value muted"><c:out value="${student.course}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">
                <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 12px; height: 12px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                Email
            </span>
            <span class="detail-value muted"><c:out value="${student.email}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">
                <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 12px; height: 12px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                Age / Gender
            </span>
            <span class="detail-value muted"><c:out value="${student.age}" /> &middot; <c:out value="${student.gender}" /></span>
        </div>
        <div class="detail-item">
            <span class="detail-label">
                <svg class="icon icon-sm" viewBox="0 0 24 24" style="width: 12px; height: 12px;"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                Username
            </span>
            <span class="detail-value muted">@<c:out value="${student.username}" /></span>
        </div>
    </div>

    <form:form modelAttribute="contactForm" method="post" action="${ctx}/student/profile/edit">
        <%@ include file="../common/csrf.jspf" %>

        <div class="form-section" style="border-top: none; padding-top: 0; margin-top: 0;">
            <h2 class="form-section-title">Editable Contact Information</h2>
            <div class="form-group">
                <label class="form-label" for="mobile">Mobile (10 digits)</label>
                <form:input path="mobile" id="mobile" maxlength="10" placeholder="10-digit mobile number" />
                <form:errors path="mobile" cssClass="field-error" element="div" />
            </div>

            <div class="form-group">
                <label class="form-label" for="address">Address</label>
                <form:textarea path="address" id="address" rows="3" maxlength="255" placeholder="Street, city" />
                <form:errors path="address" cssClass="field-error" element="div" />
            </div>
        </div>

        <div class="actions" style="margin-top: 1.5rem; justify-content: flex-end;">
            <a class="btn" href="${ctx}/student/profile">Cancel</a>
            <button type="submit" class="btn btn-primary">Save Changes</button>
        </div>
    </form:form>
</div>

<%@ include file="../common/footer.jspf" %>
