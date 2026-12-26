package com.sms.config;

import com.sms.util.CsrfUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * Ensures a per-session CSRF token is available and validates it on state-changing requests.
 */
public class CsrfInterceptor implements HandlerInterceptor {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
    private static final String FORBIDDEN_VIEW = "/WEB-INF/views/error/403.jsp";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String method = request.getMethod();
        if (SAFE_METHODS.contains(method)) {
            HttpSession existing = request.getSession(false);
            if (existing != null) {
                CsrfUtil.ensureToken(existing);
            }
            return true;
        }

        if (!CsrfUtil.isValid(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", "Invalid or expired form token. Please go back, refresh, and try again.");
            request.getRequestDispatcher(FORBIDDEN_VIEW).forward(request, response);
            return false;
        }
        return true;
    }
}
