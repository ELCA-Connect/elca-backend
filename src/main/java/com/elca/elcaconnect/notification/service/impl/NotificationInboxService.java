package com.elca.elcaconnect.notification.service.impl;

import com.elca.elcaconnect.notification.dto.response.NotificationMarkAllReadResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationUnreadCountResponse;
import com.elca.elcaconnect.notification.enums.NotificationType;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface NotificationInboxService {
    Page<NotificationResponse> getMyNotifications(
            NotificationType type,
            Boolean read,
            int page,
            int size
    );

    NotificationResponse getMyNotification(UUID notificationId);
    NotificationUnreadCountResponse getUnreadCount();
    NotificationResponse markAsRead(UUID notificationId);
    NotificationMarkAllReadResponse markAllAsRead();
}
