package com.elca.elcaconnect.wearable.entity;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "emergency_alert",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_emergency_alert_device_event",
                        columnNames = {"device_id", "event_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_emergency_alert_elder_status",
                        columnList = "elder_profile_id, status"
                ),
                @Index(
                        name = "idx_emergency_alert_received_at",
                        columnList = "received_at"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmergencyAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "alert_id", nullable = false, updatable = false)
    UUID alertId;

    @Column(name = "event_id", nullable = false, updatable = false)
    UUID eventId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    WearableDevice device;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "elder_profile_id", nullable = false)
    ElderProfile elderProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    EmergencyAlertType eventType;

    @Column(name = "reason", nullable = false, length = 80)
    String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    EmergencyAlertStatus status;

    @Column(name = "device_worn", nullable = false)
    Boolean deviceWorn;

    @Column(name = "last_heart_rate")
    Integer lastHeartRate;

    @Column(name = "last_spo2")
    Integer lastSpO2;

    @Column(name = "health_data_age_ms")
    Long healthDataAgeMs;

    @Column(name = "peak_acceleration_g", precision = 6, scale = 2)
    BigDecimal peakAccelerationG;

    @Column(name = "orientation_change_degrees", precision = 5, scale = 1)
    BigDecimal orientationChangeDegrees;

    @Column(name = "post_impact_stillness_ms")
    Long postImpactStillnessMs;

    @Column(name = "device_uptime_ms", nullable = false)
    Long deviceUptimeMs;

    @Column(name = "received_at", nullable = false)
    Instant receivedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;
}
