package com.sms.security;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Resolves the client IP address safely.
 * Reads X-Forwarded-For ONLY when TRUST_PROXY=true, taking the last hop added
 * by the trusted reverse proxy rather than the client-controllable first entry.
 */
public class ClientIpResolver {

    private final boolean trustProxy;

    public ClientIpResolver(boolean trustProxy) {
        this.trustProxy = trustProxy;
    }

    public String resolve(HttpServletRequest request) {
        if (trustProxy) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                String[] hops = forwarded.split(",");
                for (int i = hops.length - 1; i >= 0; i--) {
                    String candidate = hops[i].trim();
                    if (!candidate.isEmpty()) {
                        return candidate;
                    }
                }
            }
        }
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr == null || remoteAddr.isBlank() ? "unknown" : remoteAddr.trim();
    }
}
