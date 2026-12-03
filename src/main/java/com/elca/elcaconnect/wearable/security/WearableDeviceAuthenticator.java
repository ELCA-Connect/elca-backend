package com.elca.elcaconnect.wearable.security;

import com.elca.elcaconnect.wearable.entity.WearableDevice;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import com.elca.elcaconnect.wearable.repository.WearableDeviceRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WearableDeviceAuthenticator {
    WearableDeviceRepository deviceRepository;
    WearableCredentialManager credentialManager;

    @Transactional
    public WearableDevicePrincipal authenticate(String deviceToken) {
        ParsedDeviceToken parsedToken = parseToken(deviceToken);

        WearableDevice device = deviceRepository
                .findByDeviceId(parsedToken.deviceId())
                .orElseThrow(WearableAuthenticationException::invalidCredential);

        boolean validCredential = credentialManager.matches(parsedToken.rawSecret(), device.getCredentialHash());

        if (!validCredential) {
            throw WearableAuthenticationException.invalidCredential();
        }

        if (device.getStatus() == WearableDeviceStatus.REVOKED) {
            throw WearableAuthenticationException.revoked();
        }

        if (device.getStatus() == WearableDeviceStatus.INACTIVE) {
            throw WearableAuthenticationException.inactive();
        }

        Instant currentTime = Instant.now();
        boolean changed = false;

        if (device.getStatus() == WearableDeviceStatus.PENDING_ACTIVATION) {
            device.setStatus(WearableDeviceStatus.ACTIVE);
            device.setActivatedAt(currentTime);
            changed = true;
        }

        if (device.getLastSeenAt() == null || device.getLastSeenAt().isBefore(
                currentTime.minus(1, ChronoUnit.MINUTES))) {
            device.setLastSeenAt(currentTime);
            changed = true;
        }

        if (changed) {
            deviceRepository.saveAndFlush(device);
        }

        return new WearableDevicePrincipal(
                device.getDeviceId(),
                device.getElderProfile().getId(),
                device.getHardwareUid(),
                device.getCredentialVersion()
        );
    }

    private ParsedDeviceToken parseToken(String deviceToken) {
        if (deviceToken == null || deviceToken.isBlank()) {
            throw WearableAuthenticationException.invalidCredential();
        }

        String normalizedToken = deviceToken.strip();
        int separatorIndex = normalizedToken.indexOf('.');

        boolean invalidSeparator = separatorIndex <= 0
                        || separatorIndex
                        != normalizedToken.lastIndexOf('.')
                        || separatorIndex
                        == normalizedToken.length() - 1;

        if (invalidSeparator) {
            throw WearableAuthenticationException.invalidCredential();
        }

        String deviceIdValue = normalizedToken.substring(0, separatorIndex);
        String rawSecret = normalizedToken.substring(separatorIndex + 1);
        if (rawSecret.length() < 40 || rawSecret.length() > 100) {
            throw WearableAuthenticationException.invalidCredential();
        }

        try {
            UUID deviceId = UUID.fromString(deviceIdValue);
            return new ParsedDeviceToken(deviceId, rawSecret);

        } catch (IllegalArgumentException exception) {
            throw WearableAuthenticationException.invalidCredential();
        }
    }

    private record ParsedDeviceToken(UUID deviceId, String rawSecret) {}
}
