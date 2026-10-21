package com.elca.elcaconnect.notification.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.notification.dto.response.NotificationMarkAllReadResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationUnreadCountResponse;
import com.elca.elcaconnect.notification.entity.NotificationDelivery;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryChannel;
import com.elca.elcaconnect.notification.enums.NotificationType;
import com.elca.elcaconnect.notification.error.NotificationErrorCode;
import com.elca.elcaconnect.notification.mapper.NotificationMapper;
import com.elca.elcaconnect.notification.repository.NotificationDeliveryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationInboxServiceImpl implements NotificationInboxService {
    NotificationDeliveryRepository deliveryRepository;
    NotificationMapper notificationMapper;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyNotifications(NotificationType type, Boolean read, int page, int size) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        PageRequest pageable = PageRequest.of(page, size);

        Page<NotificationDelivery> deliveryPage = deliveryRepository.findNotificationInbox(
                        currentUser.getId(),
                        NotificationDeliveryChannel.IN_APP,
                        type,
                        read,
                        pageable
                );

        return deliveryPage.map(notificationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getMyNotification(UUID notificationId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        NotificationDelivery delivery = requireUserNotification(notificationId, currentUser.getId());
        return notificationMapper.toResponse(delivery);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationUnreadCountResponse getUnreadCount() {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        long unreadCount = deliveryRepository
                .countByRecipientUser_IdAndChannelAndReadAtIsNull(currentUser.getId(), NotificationDeliveryChannel.IN_APP);

        return new NotificationUnreadCountResponse(unreadCount);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(UUID notificationId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        NotificationDelivery delivery = requireUserNotification(notificationId, currentUser.getId());

        if (delivery.getReadAt() == null) {
            delivery.setReadAt(Instant.now());
            deliveryRepository.saveAndFlush(delivery);
        }

        return notificationMapper.toResponse(delivery);
    }

    @Override
    @Transactional
    public NotificationMarkAllReadResponse markAllAsRead() {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        int updatedCount = deliveryRepository.markAllAsRead(
                currentUser.getId(),
                NotificationDeliveryChannel.IN_APP,
                Instant.now()
        );

        return new NotificationMarkAllReadResponse(updatedCount);
    }

    private NotificationDelivery requireUserNotification(UUID notificationId, UUID appUserId) {
        return deliveryRepository.findByNotification_NotificationIdAndRecipientUser_IdAndChannel(
                        notificationId,
                        appUserId,
                        NotificationDeliveryChannel.IN_APP
                )
                .orElseThrow(() -> new BusinessException(NotificationErrorCode.NOTIFICATION_NOT_FOUND));
    }
}
