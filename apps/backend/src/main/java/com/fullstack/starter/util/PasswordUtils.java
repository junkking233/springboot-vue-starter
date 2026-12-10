package com.fullstack.starter.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class PasswordUtils {

    public static final String PREFIX = "aes256gcm:";

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int KEY_BYTES = 32;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKeySpec keySpec;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordUtils(@Value("${app.auth.password-aes-key}") String passwordAesKey) {
        this.keySpec = new SecretKeySpec(decodeKey(passwordAesKey), "AES");
    }

    public static byte[] decodeKey(String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalArgumentException("PASSWORD_AES_KEY must not be blank");
        }
        final byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Key.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("PASSWORD_AES_KEY must be valid Base64", ex);
        }
        if (keyBytes.length != KEY_BYTES) {
            throw new IllegalArgumentException("PASSWORD_AES_KEY must decode to exactly 32 bytes (256 bits)");
        }
        return keyBytes;
    }

    public boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX);
    }

    public String encryptIfNeeded(String rawOrEncrypted) {
        if (rawOrEncrypted == null) {
            return null;
        }
        if (isEncrypted(rawOrEncrypted) && decryptOrNull(rawOrEncrypted) != null) {
            return rawOrEncrypted;
        }
        return encrypt(rawOrEncrypted);
    }

    public String encrypt(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password must not be null");
        }
        try {
            byte[] iv = new byte[IV_BYTES];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(rawPassword.getBytes(StandardCharsets.UTF_8));
            return PREFIX
                    + Base64.getEncoder().encodeToString(iv)
                    + ":"
                    + Base64.getEncoder().encodeToString(ciphertext);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("AES-256-GCM encryption failed", ex);
        }
    }

    public boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null || !isEncrypted(storedPassword)) {
            return false;
        }
        byte[] decrypted = decryptOrNull(storedPassword);
        if (decrypted == null) {
            return false;
        }
        return MessageDigest.isEqual(decrypted, rawPassword.getBytes(StandardCharsets.UTF_8));
    }

    private byte[] decryptOrNull(String storedPassword) {
        if (!isEncrypted(storedPassword)) {
            return null;
        }
        String body = storedPassword.substring(PREFIX.length());
        String[] parts = body.split(":", 3);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            return null;
        }
        try {
            byte[] iv = Base64.getDecoder().decode(parts[0]);
            byte[] ciphertext = Base64.getDecoder().decode(parts[1]);
            if (iv.length != IV_BYTES || ciphertext.length < TAG_BITS / 8) {
                return null;
            }
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(ciphertext);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            return null;
        }
    }
}
