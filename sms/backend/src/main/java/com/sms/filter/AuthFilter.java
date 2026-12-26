package com.sms.filter;

import com.sms.security.SessionKeys;
import com.sms.util.JsonResponses;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.IOException;

/**
 * Third filter in chain: protects /api/v1/admin/*, /api/v1/student/*, and /api/v1/auth/me.
 * Returns 401 JSON when unauthenticated and 403 JSON on role mismatch.
 * Copies userId, username, and role into request attributes for controllers.
 */
public class AuthFilter implements Filter {

    private JsonResponses jsonResponses;

    @Override
    public void init(FilterConfig filterConfig) {
        WebApplicationContext ctx =
                WebApplicationContextUtils.getRequiredWebApplicationContext(filterConfig.getServletContext());
        this.jsonResponses = ctx.getBean(JsonResponses.class);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.USER_ID) == null) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "UNAUTHENTICATED", "Authentication required.", null);
            return;
        }

        Object userId = session.getAttribute(SessionKeys.USER_ID);
        Object username = session.getAttribute(SessionKeys.USERNAME);
        String role = (String) session.getAttribute(SessionKeys.ROLE);

        String path = req.getRequestURI().substring(req.getContextPath().length());
        boolean isAdminPath = path.equals("/api/v1/admin") || path.startsWith("/api/v1/admin/");
        boolean isStudentPath = path.equals("/api/v1/student") || path.startsWith("/api/v1/student/");

        if ((isAdminPath && !SessionKeys.ROLE_ADMIN.equals(role))
                || (isStudentPath && !SessionKeys.ROLE_STUDENT.equals(role))) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_FORBIDDEN,
                    "FORBIDDEN", "Access denied for this role.", null);
            return;
        }

        req.setAttribute(SessionKeys.USER_ID, userId);
        req.setAttribute(SessionKeys.USERNAME, username);
        req.setAttribute(SessionKeys.ROLE, role);

        chain.doFilter(req, resp);
    }
}
