package com.sms.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void hashProducesDistinctSaltedBcryptHashes() {
        String first = PasswordUtil.hash("Secret@123");
        String second = PasswordUtil.hash("Secret@123");

        assertTrue(first.startsWith("$2a$10$"));
        assertTrue(second.startsWith("$2a$10$"));
        assertNotEquals(first, second);
    }

    @Test
    void verifyMatchesCorrectPasswordAndRejectsWrongPassword() {
        String hash = PasswordUtil.hash("Secret@123");

        assertTrue(PasswordUtil.verify("Secret@123", hash));
        assertFalse(PasswordUtil.verify("secret@123", hash));
        assertFalse(PasswordUtil.verify("WrongPass1", hash));
    }

    @Test
    void verifyHandlesNullBlankAndMalformedInputsSafely() {
        String validHash = PasswordUtil.hash("Secret@123");

        assertFalse(PasswordUtil.verify(null, validHash));
        assertFalse(PasswordUtil.verify("", validHash));
        assertFalse(PasswordUtil.verify("Secret@123", null));
        assertFalse(PasswordUtil.verify("Secret@123", "   "));
        assertFalse(PasswordUtil.verify("Secret@123", "not-a-bcrypt-hash"));
    }

    @Test
    void hashRejectsNullOrBlankPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash("   "));
    }
}
