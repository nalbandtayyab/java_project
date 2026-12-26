package com.sms.web.controller;

import com.sms.domain.Student;
import com.sms.exception.LockedException;
import com.sms.security.ClientIpResolver;
import com.sms.security.CsrfTokenService;
import com.sms.security.RegistrationRateLimiter;
import com.sms.security.SessionKeys;
import com.sms.service.StudentService;
import com.sms.web.StudentMapper;
import com.sms.web.dto.AuthMeResponse;
import com.sms.web.dto.CsrfResponse;
import com.sms.web.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;

/**
 * Auth support endpoints relative to DispatcherServlet (/api/v1/*).
 * Login (/api/v1/auth/login) and logout (/api/v1/auth/logout) are owned by servlets.
 */
@RestController
@Tag(name = "Auth")
public class AuthController {

    private final StudentService studentService;
    private final CsrfTokenService csrfTokenService;
    private final RegistrationRateLimiter registrationRateLimiter;
    private final ClientIpResolver clientIpResolver;

    public AuthController(StudentService studentService,
                          CsrfTokenService csrfTokenService,
                          RegistrationRateLimiter registrationRateLimiter,
                          ClientIpResolver clientIpResolver) {
        this.studentService = Objects.requireNonNull(studentService, "studentService must not be null");
        this.csrfTokenService = Objects.requireNonNull(csrfTokenService, "csrfTokenService must not be null");
        this.registrationRateLimiter = Objects.requireNonNull(registrationRateLimiter, "registrationRateLimiter must not be null");
        this.clientIpResolver = Objects.requireNonNull(clientIpResolver, "clientIpResolver must not be null");
    }

    @GetMapping("/csrf")
    @Operation(summary = "Issue or return the session CSRF token and remembered username")
    @ApiResponse(responseCode = "200", description = "CSRF token returned")
    public CsrfResponse csrf(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = csrfTokenService.ensureToken(session);
        String remembered = readCookie(request, SessionKeys.REMEMBER_COOKIE_NAME);
        return new CsrfResponse(token, (remembered == null || remembered.isBlank()) ? null : remembered);
    }

    @GetMapping("/auth/me")
    @Operation(summary = "Return the currently authenticated user from session")
    @ApiResponse(responseCode = "200", description = "Authenticated user")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    public AuthMeResponse me(HttpServletRequest request) {
        int userId = (Integer) request.getAttribute(SessionKeys.USER_ID);
        String role = (String) request.getAttribute(SessionKeys.ROLE);
        String username = (String) request.getAttribute(SessionKeys.USERNAME);
        return new AuthMeResponse(userId, role, username);
    }

    @PostMapping("/auth/register")
    @Operation(summary = "Register a new student account (no auto-login)")
    @ApiResponse(responseCode = "201", description = "Student registered")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "409", description = "Duplicate username or email")
    @ApiResponse(responseCode = "429", description = "Registration rate limit exceeded")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest body,
                                                        HttpServletRequest request) {
        String clientIp = clientIpResolver.resolve(request);
        OptionalLong wait = registrationRateLimiter.tryAcquire(clientIp);
        if (wait.isPresent()) {
            throw new LockedException("Too many registration attempts.", wait.getAsLong());
        }
        Student created = studentService.register(StudentMapper.toCommand(body));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("username", created.getUsername()));
    }

    private String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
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
}
