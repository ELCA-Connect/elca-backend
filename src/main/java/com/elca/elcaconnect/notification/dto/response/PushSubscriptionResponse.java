package com.elca.elcaconnect.notification.dto.response;

import com.elca.elcaconnect.notification.enums.PushPlatform;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;

import java.time.Instant;
import java.util.UUID;

public record PushSubscriptionResponse(
        UUID subscriptionId,
        UUID appUserId,
        String deviceId,
        String deviceName,
        PushPlatform platform,
        String appVersion,
        PushSubscriptionStatus status,
        Instant lastSeenAt,
        Instant createdAt,
        Instant updatedAt
) {
}
