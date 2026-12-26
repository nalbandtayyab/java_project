<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Sign In - CampusSMS" />
<c:set var="activeNav" value="login" />
<c:set var="layout" value="public" />
<%@ include file="common/header.jspf" %>

<div class="auth-split">
    <section class="auth-brand-panel" aria-label="About CampusSMS">
        <div>
            <span class="badge badge-course" style="background: rgba(34,211,238,0.14); color: #67e8f9; border-color: rgba(34,211,238,0.3);">
                Academic Portal
            </span>
            <h1 class="auth-brand-headline">Student records,<br>cleanly managed.</h1>
            <p class="auth-brand-copy">
                Role-separated access for administrators and students with encrypted credentials,
                validated forms, and instant directory search.
            </p>
        </div>

        <ul class="auth-feature-list">
            <li>
                <svg class="icon" viewBox="0 0 24 24"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                BCrypt password hashing &amp; CSRF-protected forms
            </li>
            <li>
                <svg class="icon" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                Fast course filtering, sorting &amp; pagination
            </li>
            <li>
                <svg class="icon" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                Self-service student registration &amp; contact updates
            </li>
        </ul>
    </section>

    <section class="auth-form-panel">
        <h2 class="auth-form-title">Welcome back</h2>
        <p class="auth-form-sub">Choose your role and enter your credentials to continue.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error" role="alert">
                <svg class="icon icon-sm" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
                <span><c:out value="${error}" /></span>
            </div>
        </c:if>
        <c:if test="${param.registered == '1'}">
            <div class="alert alert-success" role="status">
                <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                <span>Registration complete. Sign in with your new account.</span>
            </div>
        </c:if>
        <c:if test="${param.logout == '1'}">
            <div class="alert alert-success" role="status">
                <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                <span>You have been signed out safely.</span>
            </div>
        </c:if>

        <form method="post" action="${ctx}/login">
            <%@ include file="common/csrf.jspf" %>

            <div class="form-group">
                <span class="form-label">Sign in as</span>
                <div class="segmented" role="radiogroup" aria-label="Account role">
                    <input type="radio" id="role-student" name="role" value="student"
                           <c:if test="${empty selectedRole or selectedRole == 'student'}">checked</c:if>>
                    <label for="role-student">
                        <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M22 10 12 5 2 10l10 5 10-5Z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
                        Student
                    </label>
                    <input type="radio" id="role-admin" name="role" value="admin"
                           <c:if test="${selectedRole == 'admin'}">checked</c:if>>
                    <label for="role-admin">
                        <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                        Admin
                    </label>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label" for="username">Username</label>
                <input type="text" id="username" name="username" required autocomplete="username"
                       placeholder="Enter your username"
                       value="${fn:escapeXml(not empty rememberedUsername ? rememberedUsername : cookie.sms_user.value)}">
            </div>

            <div class="form-group">
                <label class="form-label" for="password">Password</label>
                <div class="password-wrap">
                    <input type="password" id="password" name="password" required
                           autocomplete="current-password" placeholder="Enter your password">
                    <button type="button" class="password-toggle" data-password-toggle="password"
                            aria-label="Show password" aria-pressed="false">
                        <svg class="icon icon-sm" viewBox="0 0 24 24"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>
                </div>
            </div>

            <div class="form-group">
                <label class="checkbox-label">
                    <input type="checkbox" name="remember" value="on"
                           <c:if test="${rememberChecked or (empty rememberedUsername and not empty cookie.sms_user.value)}">checked</c:if>>
                    Remember username
                </label>
            </div>

            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 0.5rem;">
                Sign In
                <svg class="icon icon-sm" viewBox="0 0 24 24"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
            </button>
        </form>

        <div class="auth-footer-note">
            New student? <a href="${ctx}/register">Create an account</a>
        </div>

        <div style="margin-top: 1rem; padding-top: 0.9rem; border-top: 1px solid var(--border);">
            <div class="muted" style="font-size: 0.78rem; margin-bottom: 0.5rem;">Demo accounts</div>
            <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                <button type="button" class="btn btn-sm"
                        data-demo-role="admin" data-demo-user="admin" data-demo-pass="Admin@123">
                    Fill admin
                </button>
                <button type="button" class="btn btn-sm"
                        data-demo-role="student" data-demo-user="aarav01" data-demo-pass="Student@123">
                    Fill student
                </button>
            </div>
            <div class="muted" style="font-size: 0.76rem; margin-top: 0.45rem;">
                admin / Admin@123 &middot; aarav01 / Student@123
            </div>
        </div>
    </section>
</div>

<%@ include file="common/footer.jspf" %>
