package com.elca.elcaconnect.wearable.dto.response;

import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;

import java.time.Instant;
import java.util.UUID;

public record WearableDeviceRegistrationResponse(
        UUID deviceId,
        UUID elderProfileId,
        String hardwareUid,
        String displayName,
        WearableDeviceStatus status,
        String firmwareVersion,
        String deviceToken,
        Instant createdAt
) {
}
