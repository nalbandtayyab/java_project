package com.sms.filter;

import com.sms.config.AppSettings;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.IOException;

/**
 * Second filter in chain: applies strict security headers to all responses,
 * no-store caching on /api/v1/**, and HSTS only when COOKIE_SECURE=true.
 */
public class SecurityHeadersFilter implements Filter {

    private boolean cookieSecure;

    @Override
    public void init(FilterConfig filterConfig) {
        WebApplicationContext ctx =
                WebApplicationContextUtils.getRequiredWebApplicationContext(filterConfig.getServletContext());
        this.cookieSecure = ctx.getBean(AppSettings.class).cookieSecure();
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        resp.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());
        if (path.startsWith("/api/v1")) {
            resp.setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
            resp.setHeader("Cache-Control", "no-store");
        }

        if (cookieSecure) {
            resp.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        chain.doFilter(req, resp);
    }
}
