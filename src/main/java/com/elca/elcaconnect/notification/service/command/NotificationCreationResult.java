package com.elca.elcaconnect.notification.service.command;

import java.util.UUID;

public record NotificationCreationResult(
        UUID notificationId,
        boolean created,
        long deliveryCount
) {
}
