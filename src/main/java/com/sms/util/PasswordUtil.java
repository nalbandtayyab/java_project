package com.sms.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility wrapper around jBCrypt for hashing and verifying passwords.
 */
public final class PasswordUtil {

    private static final int WORK_FACTOR = 10;

    private PasswordUtil() {
    }

    /**
     * Hashes a plain-text password using BCrypt with a random per-password salt.
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Checks a plain-text password against a stored BCrypt hash.
     * Returns false for null, blank, or malformed inputs instead of throwing.
     */
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || plainPassword.isEmpty()
                || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
