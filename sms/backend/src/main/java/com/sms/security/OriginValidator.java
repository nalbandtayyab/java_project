package com.sms.security;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Validates the HTTP Origin header on state-changing requests against
 * ALLOWED_ORIGINS and the request's own origin.
 */
public class OriginValidator {

    private final Set<String> allowedOrigins;

    public OriginValidator(List<String> allowedOrigins) {
        Set<String> normalized = new HashSet<>();
        if (allowedOrigins != null) {
            for (String origin : allowedOrigins) {
                String clean = normalizeOrigin(origin);
                if (clean != null) {
                    normalized.add(clean);
                }
            }
        }
        this.allowedOrigins = Set.copyOf(normalized);
    }

    public boolean isAllowed(HttpServletRequest request) {
        String originHeader = request.getHeader("Origin");
        if (originHeader == null || originHeader.isBlank()) {
            return true;
        }
        String origin = normalizeOrigin(originHeader);
        if (origin == null) {
            return false;
        }
        if (allowedOrigins.contains(origin)) {
            return true;
        }
        String selfOrigin = buildSelfOrigin(request);
        return origin.equals(selfOrigin);
    }

    private String buildSelfOrigin(HttpServletRequest request) {
        String scheme = request.getScheme().toLowerCase(Locale.ROOT);
        String host = request.getServerName().toLowerCase(Locale.ROOT);
        int port = request.getServerPort();
        boolean isDefault = ("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443);
        return isDefault ? scheme + "://" + host : scheme + "://" + host + ":" + port;
    }

    private String normalizeOrigin(String raw) {
        try {
            URI uri = URI.create(raw.trim());
            if (uri.getScheme() == null || uri.getHost() == null) {
                return null;
            }
            String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            int port = uri.getPort();
            boolean isDefault = port == -1
                    || ("http".equals(scheme) && port == 80)
                    || ("https".equals(scheme) && port == 443);
            return isDefault ? scheme + "://" + host : scheme + "://" + host + ":" + port;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
