package com.sms.filter;

import com.sms.util.SessionKeys;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Enforces authentication and role-based access control on /admin/* and /student/* routes.
 * Adds no-cache headers so logged-out users cannot view protected pages via the Back button.
 */
@WebFilter(filterName = "authFilter", urlPatterns = {"/admin", "/admin/*", "/student", "/student/*"})
public class AuthFilter implements Filter {

    private static final String FORBIDDEN_VIEW = "/WEB-INF/views/error/403.jsp";

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.USER_ID) == null) {
            resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/login"));
            return;
        }

        String role = (String) session.getAttribute(SessionKeys.ROLE);
        String path = req.getRequestURI().substring(req.getContextPath().length());

        boolean isAdminRoute = path.equals("/admin") || path.startsWith("/admin/");
        boolean isStudentRoute = path.equals("/student") || path.startsWith("/student/");

        if ((isAdminRoute && !SessionKeys.ROLE_ADMIN.equals(role))
                || (isStudentRoute && !SessionKeys.ROLE_STUDENT.equals(role))) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher(FORBIDDEN_VIEW).forward(req, resp);
            return;
        }

        chain.doFilter(req, resp);
    }
}
