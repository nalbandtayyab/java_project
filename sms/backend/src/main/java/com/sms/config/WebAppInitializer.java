package com.sms.config;

import com.sms.filter.AuthFilter;
import com.sms.filter.RequestIdFilter;
import com.sms.filter.SecurityHeadersFilter;
import com.sms.security.SessionKeys;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterRegistration;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRegistration;
import jakarta.servlet.SessionCookieConfig;
import jakarta.servlet.SessionTrackingMode;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import java.util.EnumSet;
import java.util.Set;

/**
 * Bootstraps Spring root (AppConfig), DispatcherServlet (WebConfig) on /api/v1/*,
 * and registers servlet filters in explicit deterministic order.
 *
 * Exact-match @WebServlet mappings (/api/v1/auth/login, /api/v1/auth/logout, /api/v1/health)
 * always win over DispatcherServlet's prefix mapping /api/v1/* in Jakarta Servlet 6.0.
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    private static final int SESSION_TIMEOUT_MINUTES = 15;

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { AppConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/api/v1/*" };
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        // Ensure unknown /api/v1/* routes throw NoHandlerFoundException for a JSON 404 response.
        registration.setInitParameter("throwExceptionIfNoHandlerFound", "true");
    }

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        String activeProfile = System.getenv("SPRING_PROFILES_ACTIVE");
        if (activeProfile == null || activeProfile.isBlank()) {
            servletContext.setInitParameter("spring.profiles.active", "dev");
        } else {
            servletContext.setInitParameter("spring.profiles.active", activeProfile.trim());
        }

        super.onStartup(servletContext);

        // 1. Request ID + access log
        FilterRegistration.Dynamic requestId =
                servletContext.addFilter("requestIdFilter", new RequestIdFilter());
        requestId.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, "/*");

        // 2. Security headers + no-store on /api/v1/**
        FilterRegistration.Dynamic securityHeaders =
                servletContext.addFilter("securityHeadersFilter", new SecurityHeadersFilter());
        securityHeaders.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, "/*");

        // 3. Authentication & role enforcement on protected API paths only
        FilterRegistration.Dynamic authFilter =
                servletContext.addFilter("authFilter", new AuthFilter());
        authFilter.addMappingForUrlPatterns(
                EnumSet.of(DispatcherType.REQUEST),
                false,
                "/api/v1/admin/*",
                "/api/v1/student/*",
                "/api/v1/auth/me"
        );

        servletContext.setSessionTimeout(SESSION_TIMEOUT_MINUTES);
        servletContext.setSessionTrackingModes(Set.of(SessionTrackingMode.COOKIE));

        boolean cookieSecure = Boolean.parseBoolean(System.getenv().getOrDefault("COOKIE_SECURE", "false"));
        SessionCookieConfig cookieConfig = servletContext.getSessionCookieConfig();
        cookieConfig.setName(SessionKeys.SESSION_COOKIE_NAME);
        cookieConfig.setHttpOnly(true);
        cookieConfig.setSecure(cookieSecure);
        cookieConfig.setAttribute("SameSite", "Lax");
    }
}
