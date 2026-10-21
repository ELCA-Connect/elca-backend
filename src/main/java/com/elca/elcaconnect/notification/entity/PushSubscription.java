package com.elca.elcaconnect.notification.entity;

import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.notification.enums.PushPlatform;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;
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
        name = "push_subscription",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_push_subscription_firebase_installation",
                        columnNames = "firebase_installation_id"
                ),
                @UniqueConstraint(
                        name = "uk_push_subscription_user_device",
                        columnNames = {"app_user_id", "device_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_push_subscription_user_status",
                        columnList = "app_user_id, status"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PushSubscription {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "subscription_id", nullable = false)
    UUID subscriptionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "app_user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_push_subscription_app_user")
    )
    AppUser appUser;

    @Column(name = "firebase_installation_id", nullable = false, length = 255)
    String firebaseInstallationId;

    @Column(name = "device_id", nullable = false, length = 255)
    String deviceId;

    @Column(name = "device_name", length = 200)
    String deviceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 20)
    PushPlatform platform;

    @Column(name = "app_version", length = 50)
    String appVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    PushSubscriptionStatus status;

    @Column(name = "last_seen_at", nullable = false)
    Instant lastSeenAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;
}
