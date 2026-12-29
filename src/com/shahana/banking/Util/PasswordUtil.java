package com.shahana.banking.Util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.regex.Pattern;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility class for validating, hashing, and verifying card PINs and passwords.
 */
public final class PasswordUtil {
    private static final Pattern PIN_PATTERN = Pattern.compile("^\\d{4}$");
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 65536;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static boolean isValidPin(String pin) {
        return ValidationUtil.isNotBlank(pin) && PIN_PATTERN.matcher(pin.trim()).matches();
    }

    public static String hashPin(String pin) {
        if (!isValidPin(pin)) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        }
        return hashSecret(pin.trim());
    }

    public static boolean verifyPin(String rawPin, String storedHash) {
        if (!isValidPin(rawPin)) {
            return false;
        }
        return verifySecret(rawPin.trim(), storedHash);
    }

    public static String hashSecret(String rawSecret) {
        if (!ValidationUtil.isNotBlank(rawSecret)) {
            throw new IllegalArgumentException("Secret value cannot be empty.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derivedHash = pbkdf2(rawSecret.toCharArray(), salt);
        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(derivedHash);
    }

    public static boolean verifySecret(String rawSecret, String storedHash) {
        if (!ValidationUtil.isNotBlank(rawSecret) || !ValidationUtil.isNotBlank(storedHash)) {
            return false;
        }
        String[] parts = storedHash.split(":");
        if (parts.length != 2) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
            byte[] actualHash = pbkdf2(rawSecret.toCharArray(), salt);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] secret, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(secret, salt, ITERATIONS, KEY_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing algorithm unavailable.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
