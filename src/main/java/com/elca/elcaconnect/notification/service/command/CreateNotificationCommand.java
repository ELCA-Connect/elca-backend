package com.elca.elcaconnect.notification.service.command;

import com.elca.elcaconnect.notification.enums.NotificationSeverity;
import com.elca.elcaconnect.notification.enums.NotificationSourceType;
import com.elca.elcaconnect.notification.enums.NotificationType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record CreateNotificationCommand(
        UUID elderProfileId,
        NotificationType type,
        NotificationSeverity severity,
        NotificationSourceType sourceType,
        UUID sourceId,
        String deduplicationKey,
        String title,
        String body,
        Map<String, Object> data,
        Instant occurredAt
) {
}
