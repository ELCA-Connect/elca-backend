package com.elca.elcaconnect.wearable.entity;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "wearable_device",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_wearable_device_hardware_uid",
                        columnNames = "hardware_uid"
                )
        },
        indexes = {
                @Index(
                        name = "idx_wearable_device_elder_status",
                        columnList = "elder_profile_id, status"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WearableDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "device_id", nullable = false, updatable = false)
    UUID deviceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "elder_profile_id", nullable = false)
    ElderProfile elderProfile;

    @Column(name = "hardware_uid", nullable = false, length = 64)
    String hardwareUid;

    @Column(name = "display_name", nullable = false, length = 100)
    String displayName;

    @Column(name = "credential_hash", nullable = false, length = 64)
    String credentialHash;

    @Column(name = "credential_version", nullable = false)
    Integer credentialVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    WearableDeviceStatus status;

    @Column(name = "firmware_version", length = 50)
    String firmwareVersion;

    @Column(name = "last_seen_at")
    Instant lastSeenAt;

    @Column(name = "activated_at")
    Instant activatedAt;

    @Column(name = "revoked_at")
    Instant revokedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;
}
