package com.sms.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.config.AppSettings;
import com.sms.domain.Role;
import com.sms.exception.AuthenticationException;
import com.sms.exception.LockedException;
import com.sms.security.ClientIpResolver;
import com.sms.security.CsrfTokenService;
import com.sms.security.OriginValidator;
import com.sms.security.SessionKeys;
import com.sms.service.AuthService;
import com.sms.service.AuthService.AuthResult;
import com.sms.util.JsonResponses;
import com.sms.util.JsonResponses.ErrorField;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exact-match login servlet (/api/v1/auth/login) taking precedence over DispatcherServlet (/api/v1/*).
 * Enforces JSON content type, 4 KB body ceiling, Origin + CSRF verification, rate limiting,
 * session ID regeneration, and CSRF token rotation on success.
 */
@WebServlet(name = "loginServlet", urlPatterns = "/api/v1/auth/login")
public class LoginServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(LoginServlet.class);
    private static final int MAX_BODY_BYTES = 4096;

    private record LoginPayload(String role, String username, String password, Boolean remember) {}

    private AuthService authService;
    private ObjectMapper objectMapper;
    private JsonResponses jsonResponses;
    private CsrfTokenService csrfTokenService;
    private OriginValidator originValidator;
    private ClientIpResolver clientIpResolver;
    private AppSettings appSettings;

    @Override
    public void init() throws ServletException {
        WebApplicationContext ctx =
                WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        this.authService = ctx.getBean(AuthService.class);
        this.objectMapper = ctx.getBean(ObjectMapper.class);
        this.jsonResponses = ctx.getBean(JsonResponses.class);
        this.csrfTokenService = ctx.getBean(CsrfTokenService.class);
        this.originValidator = ctx.getBean(OriginValidator.class);
        this.clientIpResolver = ctx.getBean(ClientIpResolver.class);
        this.appSettings = ctx.getBean(AppSettings.class);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String contentType = req.getContentType();
        if (contentType == null || !contentType.toLowerCase().contains("application/json")) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "UNSUPPORTED_MEDIA_TYPE", "Content-Type must be application/json.", null);
            return;
        }

        if (!originValidator.isAllowed(req)) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_FORBIDDEN,
                    "ORIGIN_DENIED", "Request origin is not allowed.", null);
            return;
        }

        if (!csrfTokenService.isValid(req)) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_FORBIDDEN,
                    "CSRF_INVALID", "Invalid or missing CSRF token.", null);
            return;
        }

        byte[] rawBody = readBoundedBody(req);
        if (rawBody == null) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "PAYLOAD_TOO_LARGE", "Request body exceeds 4 KB limit.", null);
            return;
        }

        LoginPayload payload;
        try {
            payload = objectMapper.readValue(rawBody, LoginPayload.class);
        } catch (IOException e) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_JSON", "Malformed JSON request body.", null);
            return;
        }

        List<ErrorField> fieldErrors = validatePayload(payload);
        if (!fieldErrors.isEmpty()) {
            jsonResponses.writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "VALIDATION_ERROR", "Validation failed.", fieldErrors);
            return;
        }

        Role role = Role.fromValue(payload.role());
        String username = payload.username().trim();
        String clientIp = clientIpResolver.resolve(req);

        try {
            AuthResult result = authService.authenticate(role, username, payload.password(), clientIp);

            // Prevent session fixation by discarding any pre-login session and issuing a fresh ID.
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute(SessionKeys.USER_ID, result.userId());
            newSession.setAttribute(SessionKeys.USERNAME, result.username());
            newSession.setAttribute(SessionKeys.ROLE, result.role().getValue());
            newSession.setMaxInactiveInterval(SessionKeys.SESSION_TIMEOUT_SECONDS);

            String freshCsrf = csrfTokenService.rotateToken(newSession);
            boolean remember = Boolean.TRUE.equals(payload.remember());
            writeRememberCookie(resp, remember ? result.username() : null);

            log.info("login outcome=success role={} username={}", result.role().getValue(), result.username());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("role", result.role().getValue());
            body.put("username", result.username());
            body.put("csrfToken", freshCsrf);
            jsonResponses.writeJson(resp, HttpServletResponse.SC_OK, body);
        } catch (LockedException e) {
            log.warn("login outcome=locked username={} retryAfterSeconds={}", username, e.getRetryAfterSeconds());
            resp.setHeader("Retry-After", String.valueOf(e.getRetryAfterSeconds()));
            jsonResponses.writeError(resp, 429,
                    "TOO_MANY_ATTEMPTS", "Too many failed attempts.", null, e.getRetryAfterSeconds());
        } catch (AuthenticationException e) {
            log.info("login outcome=failed username={}", username);
            jsonResponses.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "INVALID_CREDENTIALS", "Invalid credentials.", null);
        }
    }

    private List<ErrorField> validatePayload(LoginPayload payload) {
        List<ErrorField> errors = new ArrayList<>();
        if (payload == null) {
            errors.add(new ErrorField("body", "Request body is required."));
            return errors;
        }
        if (Role.fromValue(payload.role()) == null) {
            errors.add(new ErrorField("role", "Role must be admin or student."));
        }
        if (payload.username() == null || payload.username().isBlank()) {
            errors.add(new ErrorField("username", "Username is required."));
        }
        if (payload.password() == null || payload.password().isEmpty()) {
            errors.add(new ErrorField("password", "Password is required."));
        }
        return errors;
    }

    private byte[] readBoundedBody(HttpServletRequest req) throws IOException {
        try (InputStream in = req.getInputStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_BODY_BYTES) {
                    return null;
                }
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private void writeRememberCookie(HttpServletResponse resp, String username) {
        Cookie cookie;
        if (username != null) {
            cookie = new Cookie(SessionKeys.REMEMBER_COOKIE_NAME, username);
            cookie.setMaxAge(SessionKeys.REMEMBER_COOKIE_MAX_AGE_SECONDS);
        } else {
            cookie = new Cookie(SessionKeys.REMEMBER_COOKIE_NAME, "");
            cookie.setMaxAge(0);
        }
        cookie.setHttpOnly(true);
        cookie.setSecure(appSettings.cookieSecure());
        cookie.setPath("/");
        cookie.setAttribute("SameSite", "Lax");
        resp.addCookie(cookie);
    }
}
