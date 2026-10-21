package com.elca.elcaconnect.notification.service;

import com.elca.elcaconnect.notification.enums.NotificationDeliveryProcessOutcome;

import java.util.List;
import java.util.UUID;

public interface NotificationDeliveryService {
    List<UUID> findDueDeliveryIds();

    NotificationDeliveryProcessOutcome processDelivery(UUID deliveryId);
}
