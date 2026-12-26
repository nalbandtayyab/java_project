package com.sms.servlet;

import com.sms.model.Admin;
import com.sms.model.Student;
import com.sms.service.AuthService;
import com.sms.util.CsrfUtil;
import com.sms.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.IOException;

/**
 * Handles login for both Admin and Student roles using BCrypt verification,
 * session ID regeneration, and an optional username-only remember cookie.
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";
    private static final String FORBIDDEN_VIEW = "/WEB-INF/views/error/403.jsp";
    private static final String GENERIC_ERROR = "Invalid credentials.";

    private AuthService authService;

    @Override
    public void init() throws ServletException {
        WebApplicationContext ctx =
                WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        this.authService = ctx.getBean(AuthService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req.getSession(true));
        String rememberedUsername = readCookie(req, SessionKeys.REMEMBER_COOKIE_NAME);
        if (rememberedUsername != null && !rememberedUsername.isBlank()) {
            req.setAttribute("rememberedUsername", rememberedUsername);
            req.setAttribute("rememberChecked", Boolean.TRUE);
        }
        req.setAttribute("selectedRole", SessionKeys.ROLE_STUDENT);
        req.getRequestDispatcher(LOGIN_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorMessage", "Invalid or expired form token. Please refresh the login page and try again.");
            req.getRequestDispatcher(FORBIDDEN_VIEW).forward(req, resp);
            return;
        }

        String role = trimOrEmpty(req.getParameter("role"));
        String username = trimOrEmpty(req.getParameter("username"));
        String password = req.getParameter("password");
        boolean remember = req.getParameter("remember") != null;

        if (role.isEmpty() || username.isEmpty() || password == null || password.isEmpty()) {
            failLogin(req, resp, role, username, remember);
            return;
        }

        Integer userId = null;
        String authenticatedUsername = null;
        String targetPath = null;

        if (SessionKeys.ROLE_ADMIN.equals(role)) {
            Admin admin = authService.authenticateAdmin(username, password);
            if (admin != null) {
                userId = admin.getId();
                authenticatedUsername = admin.getUsername();
                targetPath = "/admin/dashboard";
            }
        } else if (SessionKeys.ROLE_STUDENT.equals(role)) {
            Student student = authService.authenticateStudent(username, password);
            if (student != null) {
                userId = student.getStudentId();
                authenticatedUsername = student.getUsername();
                targetPath = "/student/dashboard";
            }
        }

        if (userId == null) {
            failLogin(req, resp, role, username, remember);
            return;
        }

        // Prevent session fixation by invalidating any prior session and issuing a fresh ID.
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = req.getSession(true);
        newSession.setAttribute(SessionKeys.USER_ID, userId);
        newSession.setAttribute(SessionKeys.USERNAME, authenticatedUsername);
        newSession.setAttribute(SessionKeys.ROLE, role);
        newSession.setMaxInactiveInterval(SessionKeys.SESSION_TIMEOUT_SECONDS);
        CsrfUtil.rotateToken(newSession);

        updateRememberCookie(req, resp, remember ? authenticatedUsername : null);

        String redirectUrl = req.getContextPath() + targetPath;
        resp.sendRedirect(resp.encodeRedirectURL(redirectUrl));
    }

    private void failLogin(HttpServletRequest req, HttpServletResponse resp,
                           String role, String username, boolean remember)
            throws ServletException, IOException {
        req.setAttribute("error", GENERIC_ERROR);
        req.setAttribute("rememberedUsername", username);
        req.setAttribute("selectedRole",
                SessionKeys.ROLE_ADMIN.equals(role) ? SessionKeys.ROLE_ADMIN : SessionKeys.ROLE_STUDENT);
        req.setAttribute("rememberChecked", remember);
        req.getRequestDispatcher(LOGIN_VIEW).forward(req, resp);
    }

    private void updateRememberCookie(HttpServletRequest req, HttpServletResponse resp, String username) {
        String cookiePath = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
        Cookie cookie;
        if (username != null) {
            cookie = new Cookie(SessionKeys.REMEMBER_COOKIE_NAME, username);
            cookie.setMaxAge(SessionKeys.REMEMBER_COOKIE_MAX_AGE_SECONDS);
        } else {
            cookie = new Cookie(SessionKeys.REMEMBER_COOKIE_NAME, "");
            cookie.setMaxAge(0);
        }
        cookie.setHttpOnly(true);
        cookie.setSecure(req.isSecure());
        cookie.setPath(cookiePath);
        resp.addCookie(cookie);
    }

    private String readCookie(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
