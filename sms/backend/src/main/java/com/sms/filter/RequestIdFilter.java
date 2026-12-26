package com.sms.filter;

import com.sms.security.SessionKeys;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * First filter in chain: assigns/propagates X-Request-ID in MDC and logs one
 * structured summary line per request without bodies, query strings, or secrets.
 */
public class RequestIdFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);
    private static final Pattern VALID_ID = Pattern.compile("^[A-Za-z0-9\\-_]{1,64}$");

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        String incoming = req.getHeader(SessionKeys.REQUEST_ID_HEADER);
        String requestId = (incoming != null && VALID_ID.matcher(incoming).matches())
                ? incoming
                : UUID.randomUUID().toString();

        MDC.put(SessionKeys.MDC_REQUEST_ID, requestId);
        resp.setHeader(SessionKeys.REQUEST_ID_HEADER, requestId);

        long startNanos = System.nanoTime();
        try {
            chain.doFilter(req, resp);
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            HttpSession session = req.getSession(false);
            Object username = session == null ? null : session.getAttribute(SessionKeys.USERNAME);
            log.info("method={} path={} status={} durationMs={} requestId={} username={}",
                    req.getMethod(),
                    req.getRequestURI(),
                    resp.getStatus(),
                    durationMs,
                    requestId,
                    username == null ? "-" : username);
            MDC.remove(SessionKeys.MDC_REQUEST_ID);
        }
    }
}
