package com.elca.elcaconnect.wearable.dto.response;

import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EmergencyAlertResponse(
        UUID alertId,
        UUID eventId,

        UUID deviceId,
        UUID elderProfileId,

        EmergencyAlertType eventType,
        String reason,
        EmergencyAlertStatus status,

        Boolean deviceWorn,

        Integer lastHeartRate,
        Integer lastSpO2,
        Long healthDataAgeMs,

        BigDecimal peakAccelerationG,
        BigDecimal orientationChangeDegrees,
        Long postImpactStillnessMs,

        Long deviceUptimeMs,

        Instant receivedAt,

        UUID acknowledgedByUserId,
        Instant acknowledgedAt,

        UUID closedByUserId,
        Instant closedAt,

        String resolutionNote,
        Instant createdAt
) {
}
