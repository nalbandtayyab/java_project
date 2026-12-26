<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="isEdit" value="${not empty student.studentId}" />
<c:set var="pageTitle" value="${isEdit ? 'Edit Student' : 'Add Student'} - CampusSMS" />
<c:set var="activeNav" value="${isEdit ? 'students' : 'add'}" />
<%@ include file="../common/header.jspf" %>

<c:choose>
    <c:when test="${isEdit}">
        <c:set var="formAction" value="${ctx}/admin/students/${student.studentId}/edit" />
    </c:when>
    <c:otherwise>
        <c:set var="formAction" value="${ctx}/admin/students/add" />
    </c:otherwise>
</c:choose>

<div class="page-header">
    <div>
        <h1 class="page-title"><c:out value="${isEdit ? 'Edit Student' : 'Add Student'}" /></h1>
        <p class="page-subtitle">
            <c:choose>
                <c:when test="${isEdit}">Update student details. Leave password blank to keep it unchanged.</c:when>
                <c:otherwise>Create a new student record with BCrypt-hashed credentials.</c:otherwise>
            </c:choose>
        </p>
    </div>
    <a class="btn btn-ghost" href="${ctx}/admin/students">&larr; Back to list</a>
</div>

<div class="card card-narrow" style="margin: 0;">
    <c:if test="${isEdit}">
        <div class="profile-header">
            <div class="profile-identity">
                <span class="avatar avatar-lg"><c:out value="${student.initials}" /></span>
                <div>
                    <div class="profile-name"><c:out value="${empty student.name ? 'Student' : student.name}" /></div>
                    <div class="muted">Student #<c:out value="${student.studentId}" /></div>
                </div>
            </div>
        </div>
    </c:if>

    <form:form modelAttribute="student" method="post" action="${formAction}">
        <%@ include file="../common/csrf.jspf" %>

        <div class="form-section" <c:if test="${not isEdit}">style="border-top: none; padding-top: 0; margin-top: 0;"</c:if>>
            <h2 class="form-section-title">Personal</h2>
            <div class="form-grid">
                <div class="form-group col-span-2">
                    <label class="form-label" for="name">Full Name</label>
                    <form:input path="name" id="name" maxlength="100" />
                    <form:errors path="name" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="age">Age</label>
                    <form:input path="age" id="age" type="number" min="15" max="100" />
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
                    <form:input path="email" id="email" type="email" maxlength="150" />
                    <form:errors path="email" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="mobile">Mobile (10 digits)</label>
                    <form:input path="mobile" id="mobile" maxlength="10" />
                    <form:errors path="mobile" cssClass="field-error" element="div" />
                </div>

                <div class="form-group col-span-2">
                    <label class="form-label" for="address">Address</label>
                    <form:textarea path="address" id="address" rows="2" maxlength="255" />
                    <form:errors path="address" cssClass="field-error" element="div" />
                </div>
            </div>
        </div>

        <div class="form-section">
            <h2 class="form-section-title">Academic</h2>
            <div class="form-grid">
                <div class="form-group col-span-2">
                    <label class="form-label" for="course">Course</label>
                    <form:input path="course" id="course" maxlength="100" />
                    <form:errors path="course" cssClass="field-error" element="div" />
                </div>
            </div>
        </div>

        <div class="form-section">
            <h2 class="form-section-title">Account</h2>
            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="username">Username</label>
                    <form:input path="username" id="username" maxlength="20" />
                    <span class="form-hint">4-20 alphanumeric characters.</span>
                    <form:errors path="username" cssClass="field-error" element="div" />
                </div>

                <div class="form-group">
                    <label class="form-label" for="password"><c:out value="${isEdit ? 'New Password (optional)' : 'Password'}" /></label>
                    <div class="password-wrap">
                        <c:choose>
                            <c:when test="${isEdit}">
                                <form:password path="password" id="password" showPassword="false"
                                               autocomplete="new-password" placeholder="Leave blank to keep current"
                                               data-password-meter="adminPasswordHint" data-password-optional="true" />
                            </c:when>
                            <c:otherwise>
                                <form:password path="password" id="password" showPassword="false"
                                               autocomplete="new-password" placeholder="Minimum 8 characters"
                                               data-password-meter="adminPasswordHint" />
                            </c:otherwise>
                        </c:choose>
                        <button type="button" class="password-toggle" data-password-toggle="password"
                                aria-label="Show password" aria-pressed="false">
                            <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                        </button>
                    </div>
                    <c:choose>
                        <c:when test="${isEdit}">
                            <span class="form-hint" id="adminPasswordHint">Leave blank to keep current password (min 8 chars if changing).</span>
                        </c:when>
                        <c:otherwise>
                            <span class="form-hint" id="adminPasswordHint">Minimum 8 characters (max 72).</span>
                        </c:otherwise>
                    </c:choose>
                    <form:errors path="password" cssClass="field-error" element="div" />
                </div>
            </div>
        </div>

        <div class="actions" style="margin-top: 1.5rem; justify-content: flex-end;">
            <a class="btn" href="${ctx}/admin/students">Cancel</a>
            <button type="submit" class="btn btn-primary">
                <c:out value="${isEdit ? 'Save Changes' : 'Add Student'}" />
            </button>
        </div>
    </form:form>
</div>

<%@ include file="../common/footer.jspf" %>
