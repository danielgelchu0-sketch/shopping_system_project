package com.shopping.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password and security-answer hashing utility using salted PBKDF2WithHmacSHA256.
 * Stored format: iterations:base64Salt:base64Hash
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Hashes a raw password with a random salt. */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = pbkdf2(plainPassword.toCharArray(), salt, ITERATIONS, KEY_BITS);
        return ITERATIONS + ":"
            + Base64.getEncoder().encodeToString(salt) + ":"
            + Base64.getEncoder().encodeToString(derived);
    }

    /** Verifies a raw password against a stored hash using constant-time comparison. */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String[] parts = storedHash.split(":");
        if (parts.length != 3) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = pbkdf2(plainPassword.toCharArray(), salt, iterations, expected.length * 8);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Normalizes and hashes a security question answer (case- and whitespace-insensitive). */
    public static String hashSecurityAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Security answer must not be empty.");
        }
        return hashPassword(normalizeAnswer(answer));
    }

    /** Verifies a security question answer (case- and extra-whitespace-insensitive). */
    public static boolean verifySecurityAnswer(String answer, String storedHash) {
        if (answer == null || answer.isBlank()) {
            return false;
        }
        return verifyPassword(normalizeAnswer(answer), storedHash);
    }

    private static String normalizeAnswer(String answer) {
        return answer.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    private static byte[] pbkdf2(char[] chars, byte[] salt, int iterations, int keyBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, keyBits);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing algorithm unavailable: " + ALGORITHM, e);
        }
    }

    /**
     * Helper CLI for generating hashes to paste into db/seed.sql.
     * Usage: java com.shopping.util.PasswordUtil
     */
    public static void main(String[] args) {
        System.out.println("ADMIN_PW=" + hashPassword("Admin@123"));
        System.out.println("ADMIN_ANS=" + hashSecurityAnswer("Haramaya"));
        System.out.println("JOHN_PW=" + hashPassword("Pass@123"));
        System.out.println("JOHN_ANS=" + hashSecurityAnswer("Addis Ababa"));
        System.out.println("SARA_PW=" + hashPassword("Pass@123"));
        System.out.println("SARA_ANS=" + hashSecurityAnswer("Blue"));
    }
}
