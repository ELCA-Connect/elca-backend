package com.elca.elcaconnect.notification.entity;

import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryChannel;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "notification_delivery",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_notification_delivery_recipient_channel",
                        columnNames = {"notification_id", "recipient_user_id", "channel"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_delivery_recipient_channel_created",
                        columnList = "recipient_user_id, channel, created_at"
                ),
                @Index(
                        name = "idx_delivery_channel_status_retry",
                        columnList = "channel, status, next_attempt_at"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationDelivery {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "delivery_id", nullable = false)
    UUID deliveryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "notification_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_delivery_notification")
    )
    Notification notification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "recipient_user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_delivery_recipient")
    )
    AppUser recipientUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    NotificationDeliveryChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    NotificationDeliveryStatus status;

    @Column(name = "attempt_count", nullable = false)
    Integer attemptCount = 0;

    @Column(name = "next_attempt_at")
    Instant nextAttemptAt;

    @Column(name = "sent_at")
    Instant sentAt;

    @Column(name = "failed_at")
    Instant failedAt;

    @Column(name = "failure_code", length = 100)
    String failureCode;

    @Column(name = "failure_message", length = 1000)
    String failureMessage;

    @Column(name = "read_at")
    Instant readAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;
}
