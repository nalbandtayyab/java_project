package com.sms.servlet;

import com.sms.config.AppSettings;
import com.sms.security.CsrfTokenService;
import com.sms.security.OriginValidator;
import com.sms.security.SessionKeys;
import com.sms.util.JsonResponses;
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
 * Exact-match logout servlet (/api/v1/auth/logout) taking precedence over DispatcherServlet (/api/v1/*).
 * Invalidates the active session and clears SMSSESSION while preserving the username-only sms_user cookie.
 */
@WebServlet(name = "logoutServlet", urlPatterns = "/api/v1/auth/logout")
public class LogoutServlet extends HttpServlet {

    private CsrfTokenService csrfTokenService;
    private OriginValidator originValidator;
    private JsonResponses jsonResponses;
    private AppSettings appSettings;

    @Override
    public void init() throws ServletException {
        WebApplicationContext ctx =
                WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        this.csrfTokenService = ctx.getBean(CsrfTokenService.class);
        this.originValidator = ctx.getBean(OriginValidator.class);
        this.jsonResponses = ctx.getBean(JsonResponses.class);
        this.appSettings = ctx.getBean(AppSettings.class);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!originValidator.isAllowed(req)) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_FORBIDDEN,
                    "ORIGIN_DENIED", "Request origin is not allowed.", null);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null) {
            clearSessionCookie(resp);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }

        if (!csrfTokenService.isValid(req)) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_FORBIDDEN,
                    "CSRF_INVALID", "Invalid or missing CSRF token.", null);
            return;
        }

        session.invalidate();
        clearSessionCookie(resp);
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private void clearSessionCookie(HttpServletResponse resp) {
        Cookie cookie = new Cookie(SessionKeys.SESSION_COOKIE_NAME, "");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        cookie.setSecure(appSettings.cookieSecure());
        cookie.setPath("/");
        cookie.setAttribute("SameSite", "Lax");
        resp.addCookie(cookie);
    }
}
