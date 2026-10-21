package com.elca.elcaconnect.notification.entity;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.notification.enums.NotificationSeverity;
import com.elca.elcaconnect.notification.enums.NotificationSourceType;
import com.elca.elcaconnect.notification.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "notification",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_notification_deduplication_key",
                        columnNames = "deduplication_key"
                )
        },
        indexes = {
                @Index(
                        name = "idx_notification_elder_created",
                        columnList = "elder_profile_id, created_at"
                ),
                @Index(
                        name = "idx_notification_type_occurred",
                        columnList = "type, occurred_at"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "notification_id", nullable = false)
    UUID notificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "elder_profile_id",
            foreignKey = @ForeignKey(name = "fk_notification_elder_profile")
    )
    ElderProfile elderProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 30)
    NotificationSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 50)
    NotificationSourceType sourceType;

    @Column(name = "source_id")
    UUID sourceId;

    @Column(name = "deduplication_key", nullable = false, length = 255)
    String deduplicationKey;

    @Column(name = "title", nullable = false, length = 200)
    String title;

    @Column(name = "body", nullable = false, length = 2000)
    String body;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "data", nullable = false, columnDefinition = "jsonb")
    Map<String, Object> data = new HashMap<>();

    @Column(name = "occurred_at", nullable = false)
    Instant occurredAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;
}
