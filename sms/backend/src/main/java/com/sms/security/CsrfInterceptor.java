package com.sms.security;

import com.sms.util.JsonResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;
import java.util.Set;

/**
 * Enforces Origin validation and per-session X-CSRF-Token checks on all
 * state-changing Spring MVC requests under /api/v1/**.
 */
public class CsrfInterceptor implements HandlerInterceptor {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    private final CsrfTokenService csrfTokenService;
    private final OriginValidator originValidator;
    private final JsonResponses jsonResponses;

    public CsrfInterceptor(CsrfTokenService csrfTokenService,
                           OriginValidator originValidator,
                           JsonResponses jsonResponses) {
        this.csrfTokenService = Objects.requireNonNull(csrfTokenService, "csrfTokenService must not be null");
        this.originValidator = Objects.requireNonNull(originValidator, "originValidator must not be null");
        this.jsonResponses = Objects.requireNonNull(jsonResponses, "jsonResponses must not be null");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (SAFE_METHODS.contains(request.getMethod())) {
            return true;
        }
        if (!originValidator.isAllowed(request)) {
            jsonResponses.writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    "ORIGIN_DENIED", "Request origin is not allowed.", null);
            return false;
        }
        if (!csrfTokenService.isValid(request)) {
            jsonResponses.writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    "CSRF_INVALID", "Invalid or missing CSRF token.", null);
            return false;
        }
        return true;
    }
}
