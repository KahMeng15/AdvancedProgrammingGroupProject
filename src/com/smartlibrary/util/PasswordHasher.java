package com.smartlibrary.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hashes passwords with PBKDF2 (javax.crypto, part of the JDK) so the
 * database never stores a readable password.
 *
 * Stored format:  pbkdf2-sha256$iterations$salt$hash   (all Base64 except the tag)
 * 600,000 iterations is the OWASP recommendation for PBKDF2-HmacSHA256.
 */
public final class PasswordHasher {

    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final String TAG = "pbkdf2-sha256";

    private PasswordHasher() {
    }

    /** Returns true if the value already looks like one of our hashes. */
    public static boolean isHashed(String value) {
        return value != null && value.startsWith(TAG + "$");
    }

    public static String hash(String plainPassword) {
        try {
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(plainPassword, salt, ITERATIONS);
            return TAG + "$" + ITERATIONS
                    + "$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Could not hash password", e);
        }
    }

    /**
     * Checks a password against a stored value. Also accepts plain-text
     * matches so existing accounts keep working; use upgrade() to convert
     * them to hashes on the next successful login.
     */
    public static boolean matches(String plainPassword, String stored) {
        if (stored == null || stored.isEmpty()) {
            return false;
        }
        if (!isHashed(stored)) {
            // Legacy plain-text password
            return MessageDigest.isEqual(
                    plainPassword.getBytes(), stored.getBytes());
        }
        try {
            String[] parts = stored.split("\\$");
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = pbkdf2(plainPassword, salt, iterations);
            return MessageDigest.isEqual(actual, expected);
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns a hashed version of the password unless it is already hashed. */
    public static String upgradeIfNeeded(String stored) {
        if (isHashed(stored)) {
            return stored;
        }
        return hash(stored);
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
