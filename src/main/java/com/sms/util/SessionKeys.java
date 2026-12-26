package com.sms.util;

/**
 * Shared session attribute keys, role values, and cookie/timeout constants.
 */
public final class SessionKeys {

    public static final String USER_ID = "userId";
    public static final String USERNAME = "username";
    public static final String ROLE = "role";
    public static final String CSRF_TOKEN = "csrfToken";

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_STUDENT = "student";

    public static final String REMEMBER_COOKIE_NAME = "sms_user";
    public static final int REMEMBER_COOKIE_MAX_AGE_SECONDS = 7 * 24 * 60 * 60;
    public static final int SESSION_TIMEOUT_SECONDS = 15 * 60;

    private SessionKeys() {
    }
}
