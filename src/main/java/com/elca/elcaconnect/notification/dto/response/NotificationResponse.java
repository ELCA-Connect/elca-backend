package com.elca.elcaconnect.notification.dto.response;

import com.elca.elcaconnect.notification.enums.NotificationSeverity;
import com.elca.elcaconnect.notification.enums.NotificationSourceType;
import com.elca.elcaconnect.notification.enums.NotificationType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record NotificationResponse(
        UUID notificationId,
        UUID elderProfileId,
        String elderProfileName,
        NotificationType type,
        NotificationSeverity severity,
        NotificationSourceType sourceType,
        UUID sourceId,
        String title,
        String body,
        Map<String, Object> data,
        Instant occurredAt,
        Instant createdAt,
        Instant readAt,
        boolean read
) {
}
