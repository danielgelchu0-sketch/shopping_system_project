package com.shopping.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifyPasswordWorks() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertNotNull(hash);
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash));
        assertFalse(PasswordUtil.verifyPassword("admin@123", hash));
        assertFalse(PasswordUtil.verifyPassword("wrong", hash));
        assertFalse(PasswordUtil.verifyPassword("", hash));
    }

    @Test
    void samePasswordProducesUniqueSaltedHashes() {
        String h1 = PasswordUtil.hashPassword("Pass@123");
        String h2 = PasswordUtil.hashPassword("Pass@123");
        assertNotEquals(h1, h2);
        assertTrue(PasswordUtil.verifyPassword("Pass@123", h1));
        assertTrue(PasswordUtil.verifyPassword("Pass@123", h2));
    }

    @Test
    void securityAnswerVerificationIsCaseAndWhitespaceInsensitive() {
        String hash = PasswordUtil.hashSecurityAnswer("Addis Ababa");
        assertTrue(PasswordUtil.verifySecurityAnswer("addis ababa", hash));
        assertTrue(PasswordUtil.verifySecurityAnswer("  ADDIS   ABABA  ", hash));
        assertFalse(PasswordUtil.verifySecurityAnswer("Adama", hash));
    }

    @Test
    void invalidStoredHashReturnsFalse() {
        assertFalse(PasswordUtil.verifyPassword("Pass@123", "not-a-valid-hash"));
        assertFalse(PasswordUtil.verifyPassword("Pass@123", null));
    }
}
