<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="pageTitle" value="Create Account - CampusSMS" />
<c:set var="activeNav" value="register" />
<c:set var="layout" value="public" />
<%@ include file="common/header.jspf" %>

<div class="card card-narrow">
    <div class="page-header" style="margin-bottom: 1.25rem;">
        <div>
            <h1 class="page-title">Student Registration</h1>
            <p class="page-subtitle">Fill out the details below to create your student account.</p>
        </div>
        <a class="btn btn-ghost btn-sm" href="${ctx}/login">Back to login</a>
    </div>

    <form:form modelAttribute="student" method="post" action="${ctx}/register">
        <%@ include file="common/csrf.jspf" %>

        <div class="form-section">
            <h2 class="form-section-title">Personal</h2>
            <div class="form-grid">
                <div class="form-group col-span-2">
                    <label class="form-label" for="name">Full Name</label>
                    <form:input path="name" id="name" maxlength="100" placeholder="e.g. Aarav Sharma" />
                    <form:errors path="name" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="age">Age</label>
                    <form:input path="age" id="age" type="number" min="15" max="100" placeholder="15-100" />
                    <form:errors path="age" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="gender">Gender</label>
                    <form:select path="gender" id="gender">
                        <form:option value="" label="Select gender" />
                        <form:option value="Male" label="Male" />
                        <form:option value="Female" label="Female" />
                        <form:option value="Other" label="Other" />
                    </form:select>
                    <form:errors path="gender" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="email">Email</label>
                    <form:input path="email" id="email" type="email" maxlength="150" placeholder="name@example.edu" />
                    <form:errors path="email" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="mobile">Mobile</label>
                    <form:input path="mobile" id="mobile" maxlength="10" placeholder="10-digit number" />
                    <form:errors path="mobile" cssClass="field-error" element="div" />
                </div>

                <div class="form-group col-span-2">
                    <label class="form-label" for="address">Address</label>
                    <form:textarea path="address" id="address" rows="2" maxlength="255" placeholder="Street, city" />
                    <form:errors path="address" cssClass="field-error" element="div" />
                </div>
            </div>
        </div>

        <div class="form-section">
            <h2 class="form-section-title">Academic</h2>
            <div class="form-grid">
                <div class="form-group col-span-2">
                    <label class="form-label" for="course">Course</label>
                    <form:input path="course" id="course" maxlength="100" placeholder="e.g. B.Tech Computer Science" />
                    <form:errors path="course" cssClass="field-error" element="div" />
                </div>
            </div>
        </div>

        <div class="form-section">
            <h2 class="form-section-title">Account</h2>
            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="username">Username</label>
                    <form:input path="username" id="username" maxlength="20" autocomplete="username" placeholder="4-20 alphanumeric" />
                    <span class="form-hint">Letters and digits only.</span>
                    <form:errors path="username" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="password">Password</label>
                    <div class="password-wrap">
                        <form:password path="password" id="password" showPassword="false"
                                       autocomplete="new-password" placeholder="Minimum 8 characters"
                                       data-password-meter="regPasswordHint" />
                        <button type="button" class="password-toggle" data-password-toggle="password"
                                aria-label="Show password" aria-pressed="false">
                            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                        </button>
                    </div>
                    <span class="form-hint" id="regPasswordHint">Minimum 8 characters (max 72).</span>
                    <form:errors path="password" cssClass="field-error" element="div" />
                </div>
            </div>
        </div>

        <div class="actions" style="margin-top: 1.5rem; justify-content: flex-end;">
            <a class="btn" href="${ctx}/login">Cancel</a>
            <button type="submit" class="btn btn-primary">Create Account</button>
        </div>
    </form:form>
</div>

<%@ include file="common/footer.jspf" %>
