package com.sms.security;

/**
 * Shared session attribute names, request attribute names, cookie constants, and role values.
 */
public final class SessionKeys {

    public static final String USER_ID = "userId";
    public static final String USERNAME = "username";
    public static final String ROLE = "role";
    public static final String CSRF_TOKEN = "csrfToken";

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_STUDENT = "student";

    public static final String SESSION_COOKIE_NAME = "SMSSESSION";
    public static final String REMEMBER_COOKIE_NAME = "sms_user";
    public static final int SESSION_TIMEOUT_SECONDS = 15 * 60;
    public static final int REMEMBER_COOKIE_MAX_AGE_SECONDS = 7 * 24 * 60 * 60;

    public static final String CSRF_HEADER_NAME = "X-CSRF-Token";
    public static final String REQUEST_ID_HEADER = "X-Request-ID";
    public static final String MDC_REQUEST_ID = "requestId";

    private SessionKeys() {
    }
}
