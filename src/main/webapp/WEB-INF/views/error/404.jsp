<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="404 Not Found - CampusSMS" />
<c:set var="layout" value="public" />
<%@ include file="../common/header.jspf" %>

<div class="card card-center">
    <div class="error-code">404</div>
    <h1 class="page-title" style="font-size: 1.3rem;">Page Not Found</h1>
    <p class="page-subtitle" style="margin-bottom: 1.5rem;">
        <c:out value="${empty errorMessage ? 'The page or student record you requested could not be found.' : errorMessage}" />
    </p>
    <c:choose>
        <c:when test="${sessionScope.role == 'admin'}">
            <a class="btn btn-primary" href="${ctx}/admin/dashboard">Back to Admin Dashboard</a>
        </c:when>
        <c:when test="${sessionScope.role == 'student'}">
            <a class="btn btn-primary" href="${ctx}/student/dashboard">Back to Student Dashboard</a>
        </c:when>
        <c:otherwise>
            <a class="btn btn-primary" href="${ctx}/login">Go to Login</a>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../common/footer.jspf" %>
