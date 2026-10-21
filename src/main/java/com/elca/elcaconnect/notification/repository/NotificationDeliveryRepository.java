package com.elca.elcaconnect.notification.repository;

import com.elca.elcaconnect.notification.entity.NotificationDelivery;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryChannel;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryStatus;
import com.elca.elcaconnect.notification.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, UUID> {
    long countByNotification_NotificationId(UUID notificationId);

    Slice<NotificationDelivery> findAllByChannelAndStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
            NotificationDeliveryChannel channel,
            NotificationDeliveryStatus status,
            Instant currentTime,
            Pageable pageable
    );

    /**
     * Lấy đầy đủ notification, elder profile và recipient
     * để xử lý một delivery.
     */
    @EntityGraph(attributePaths = {"notification", "notification.elderProfile", "recipientUser"})
    Optional<NotificationDelivery> findByDeliveryId(UUID deliveryId);

    @Query(
            value = """
                    SELECT delivery
                    FROM NotificationDelivery delivery
                    JOIN FETCH delivery.notification notification
                    JOIN FETCH notification.elderProfile elderProfile
                    WHERE delivery.recipientUser.id = :appUserId
                      AND delivery.channel = :channel
                      AND (
                            :type IS NULL
                            OR notification.type = :type
                      )
                      AND (
                            :readStatus IS NULL
                            OR (
                                :readStatus = true
                                AND delivery.readAt IS NOT NULL
                            )
                            OR (
                                :readStatus = false
                                AND delivery.readAt IS NULL
                            )
                      )
                    ORDER BY notification.occurredAt DESC,
                             notification.createdAt DESC
                    """,
            countQuery = """
                    SELECT COUNT(delivery)
                    FROM NotificationDelivery delivery
                    JOIN delivery.notification notification
                    WHERE delivery.recipientUser.id = :appUserId
                      AND delivery.channel = :channel
                      AND (
                            :type IS NULL
                            OR notification.type = :type
                      )
                      AND (
                            :readStatus IS NULL
                            OR (
                                :readStatus = true
                                AND delivery.readAt IS NOT NULL
                            )
                            OR (
                                :readStatus = false
                                AND delivery.readAt IS NULL
                            )
                      )
                    """
    )
    Page<NotificationDelivery> findNotificationInbox(
            @Param("appUserId") UUID appUserId,
            @Param("channel") NotificationDeliveryChannel channel,
            @Param("type") NotificationType type,
            @Param("readStatus") Boolean readStatus,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"notification", "notification.elderProfile", "recipientUser"})
    Optional<NotificationDelivery> findByNotification_NotificationIdAndRecipientUser_IdAndChannel(
            UUID notificationId,
            UUID appUserId,
            NotificationDeliveryChannel channel
    );

    long countByRecipientUser_IdAndChannelAndReadAtIsNull(UUID appUserId, NotificationDeliveryChannel channel);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE NotificationDelivery delivery
               SET delivery.readAt = :readAt,
                   delivery.updatedAt = :readAt
             WHERE delivery.recipientUser.id = :appUserId
               AND delivery.channel = :channel
               AND delivery.readAt IS NULL
            """)
    int markAllAsRead(
            @Param("appUserId") UUID appUserId,
            @Param("channel") NotificationDeliveryChannel channel,
            @Param("readAt") Instant readAt
    );
}
