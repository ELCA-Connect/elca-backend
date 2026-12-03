package com.elca.elcaconnect.wearable.security;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class WearableCredentialManager {
    private static final int SECRET_SIZE_BYTES = 32;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateSecret() {
        byte[] secretBytes = new byte[SECRET_SIZE_BYTES];
        secureRandom.nextBytes(secretBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(secretBytes);
    }

    public String buildDeviceToken(UUID deviceId, String rawSecret) {
        return deviceId + "." + rawSecret;
    }

    public String hashSecret(String rawSecret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest(rawSecret.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public boolean matches(String rawSecret, String expectedHash) {
        if (rawSecret == null || expectedHash == null) {
            return false;
        }

        try {
            byte[] actualHash = HexFormat.of()
                    .parseHex(hashSecret(rawSecret));

            byte[] storedHash = HexFormat.of()
                    .parseHex(expectedHash);

            return MessageDigest.isEqual(actualHash, storedHash);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
