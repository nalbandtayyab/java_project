package com.sms.util;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Instance-based BCrypt wrapper configured with a cost factor from AppConfig.
 * Enforces BCrypt's 72-byte UTF-8 input ceiling instead of silently truncating.
 */
public class PasswordUtil {

    public static final int MAX_PASSWORD_BYTES = 72;

    private final int cost;
    private final String dummyHash;

    public PasswordUtil(int cost) {
        if (cost < 4 || cost > 31) {
            throw new IllegalArgumentException("BCRYPT_COST must be between 4 and 31.");
        }
        this.cost = cost;
        // Generated at startup so unknown-user authentication still pays full BCrypt cost.
        this.dummyHash = BCrypt.hashpw("dummy-timing-shield-value", BCrypt.gensalt(cost));
    }

    public int getCost() {
        return cost;
    }

    public String getDummyHash() {
        return dummyHash;
    }

    public String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank.");
        }
        if (plainPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException("Password must be at most 72 bytes.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(cost));
    }

    public boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || plainPassword.isEmpty()
                || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        if (plainPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            return false;
        }
        try {
            String computed = BCrypt.hashpw(plainPassword, storedHash);
            return MessageDigest.isEqual(
                    computed.getBytes(StandardCharsets.UTF_8),
                    storedHash.getBytes(StandardCharsets.UTF_8)
            );
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Returns true when a stored BCrypt hash uses a lower/different cost factor than configured.
     */
    public boolean needsRehash(String storedHash) {
        if (storedHash == null || storedHash.length() < 7 || !storedHash.startsWith("$2")) {
            return false;
        }
        try {
            int secondDollar = storedHash.indexOf('$', 1);
            int thirdDollar = storedHash.indexOf('$', secondDollar + 1);
            int existingCost = Integer.parseInt(storedHash.substring(secondDollar + 1, thirdDollar));
            return existingCost != cost;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
