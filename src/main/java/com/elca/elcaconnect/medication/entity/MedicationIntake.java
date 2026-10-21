package com.elca.elcaconnect.medication.entity;

import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medication.enums.MedicationIntakeResolutionSource;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "medication_intake",
        schema = "elca",
        uniqueConstraints = {@UniqueConstraint(name = "uk_med_intake_schedule_time", columnNames = {"schedule_id", "scheduled_at"})},
        indexes = {
                @Index(
                        name = "idx_med_intake_status_scheduled",
                        columnList = "status, scheduled_at"
                ),
                @Index(
                        name = "idx_med_intake_resolved_by_user",
                        columnList = "resolved_by_user_id"
                )
        }
)
public class MedicationIntake {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "intake_id", nullable = false, updatable = false)
    UUID intakeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false, foreignKey = @ForeignKey(name = "fk_med_intake_schedule"))
    MedicationSchedule schedule;


    @Column(name = "scheduled_at", nullable = false, updatable = false)
    Instant scheduledAt;

    @Column(name = "zone_id", nullable = false, updatable = false, length = 50)
    String zoneId;

    @Column(name = "dose_amount", nullable = false, updatable = false, precision = 10, scale = 2)
    BigDecimal doseAmount;

    @Column(name = "dose_unit", nullable = false, updatable = false, length = 30)
    String doseUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    MedicationIntakeStatus status;

    @Column(name = "taken_at")
    Instant takenAt;

    @Column(name = "resolved_at")
    Instant resolvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_user_id", foreignKey = @ForeignKey(name = "fk_med_intake_resolved_by_user"))
    AppUser resolvedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_source", length = 30)
    MedicationIntakeResolutionSource resolutionSource;

    @Column(name = "notes", length = 1000)
    String notes;

    @Column(name = "reminder_triggered_at")
    Instant reminderTriggeredAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;
}
