package com.elca.elcaconnect.healthmeasurement.entity;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.wearable.entity.WearableDevice;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "health_measurement",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_health_measurement_device_sample",
                        columnNames = {
                                "device_id",
                                "sample_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_health_measurement_elder_measured",
                        columnList = "elder_profile_id, measured_at"
                ),
                @Index(
                        name = "idx_health_measurement_device_measured",
                        columnList = "device_id, measured_at"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HealthMeasurement {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "measurement_id", nullable = false)
    UUID measurementId;

    @Column(name = "sample_id", nullable = false)
    UUID sampleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "device_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_health_measurement_device"
            )
    )
    WearableDevice device;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "elder_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_health_measurement_elder_profile"
            )
    )
    ElderProfile elderProfile;

    @Column(name = "heart_rate_bpm", nullable = false)
    Integer heartRateBpm;

    @Column(name = "spo2_percent", nullable = false)
    Integer spo2Percent;

    @Column(name = "measured_at", nullable = false)
    Instant measuredAt;

    @Column(name = "received_at", nullable = false)
    Instant receivedAt;

    @Column(name = "device_uptime_ms", nullable = false)
    Long deviceUptimeMs;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    Instant createdAt;
}
