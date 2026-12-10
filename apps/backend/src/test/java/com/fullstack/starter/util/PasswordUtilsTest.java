package com.fullstack.starter.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilsTest {

    private static final String TEST_KEY = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));
    private static final String OTHER_KEY = Base64.getEncoder()
            .encodeToString("fedcba9876543210fedcba9876543210".getBytes(StandardCharsets.UTF_8));

    private final PasswordUtils passwordUtils = new PasswordUtils(TEST_KEY);

    @Test
    void encryptsAndMatchesConfiguredDefaultPasswords() {
        String adminCipher = passwordUtils.encrypt("admin123");
        String userCipher = passwordUtils.encrypt("123456");

        assertTrue(adminCipher.startsWith(PasswordUtils.PREFIX));
        assertTrue(userCipher.startsWith(PasswordUtils.PREFIX));
        assertTrue(passwordUtils.matches("admin123", adminCipher));
        assertTrue(passwordUtils.matches("123456", userCipher));
        assertFalse(passwordUtils.matches("wrong-password", adminCipher));
    }

    @Test
    void usesRandomIvForEachEncryption() {
        String first = passwordUtils.encrypt("admin123");
        String second = passwordUtils.encrypt("admin123");

        assertNotEquals(first, second);
        assertTrue(passwordUtils.matches("admin123", first));
        assertTrue(passwordUtils.matches("admin123", second));
    }

    @Test
    void encryptIfNeededIsIdempotentAndRejectsSpoofedPrefix() {
        String existing = passwordUtils.encrypt("admin123");
        assertEquals(existing, passwordUtils.encryptIfNeeded(existing));

        String spoofed = PasswordUtils.PREFIX + "not-valid:ciphertext";
        String encrypted = passwordUtils.encryptIfNeeded(spoofed);
        assertNotEquals(spoofed, encrypted);
        assertTrue(passwordUtils.matches(spoofed, encrypted));
    }

    @Test
    void rejectsWrongKeyTamperedCiphertextAndLegacyMd5() {
        String cipher = passwordUtils.encrypt("admin123");
        PasswordUtils otherUtils = new PasswordUtils(OTHER_KEY);
        assertFalse(otherUtils.matches("admin123", cipher));

        char lastChar = cipher.charAt(cipher.length() - 1);
        String tampered = cipher.substring(0, cipher.length() - 1) + (lastChar == 'A' ? 'B' : 'A');
        assertFalse(passwordUtils.matches("admin123", tampered));

        assertFalse(passwordUtils.matches("admin123", "0192023a7bbd73250516f069df18b500"));
        assertFalse(passwordUtils.matches("admin123", null));
        assertFalse(passwordUtils.matches(null, cipher));
    }

    @Test
    void matchesCiphertextGeneratedByPythonWorkflowScript() {
        String pythonGenerated = "aes256gcm:AQIDBAUGBwgJCgsM:b4x8R07Nz4QKdjqIXg4VLemPLg7g/AAB";
        assertTrue(passwordUtils.matches("admin123", pythonGenerated));
        assertFalse(passwordUtils.matches("123456", pythonGenerated));
    }

    @Test
    void validatesKeyLengthOnConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new PasswordUtils(""));
        assertThrows(IllegalArgumentException.class, () -> new PasswordUtils("not-base64!!!"));
        String shortKey = Base64.getEncoder().encodeToString("too-short-16byte".getBytes(StandardCharsets.UTF_8));
        assertThrows(IllegalArgumentException.class, () -> new PasswordUtils(shortKey));
    }
}
