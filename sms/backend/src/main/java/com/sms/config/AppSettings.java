package com.sms.config;

import java.util.Arrays;
import java.util.List;

/**
 * Immutable environment-driven runtime settings validated at startup.
 * Secrets (DB_PASSWORD, ADMIN_BOOTSTRAP_PASSWORD) intentionally have no default values.
 */
public record AppSettings(
        boolean prodProfile,
        String dbUrl,
        String dbUser,
        String dbPassword,
        int dbPoolMaxSize,
        int dbPoolMinIdle,
        boolean cookieSecure,
        boolean trustProxy,
        List<String> allowedOrigins,
        int bcryptCost,
        int loginMaxFails,
        int loginLockMinutes,
        boolean openapiEnabled,
        String adminBootstrapUsername,
        String adminBootstrapPassword
) {
    public static List<String> parseOrigins(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
