package com.elca.elcaconnect.medicalappointment.entity;

import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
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
        name = "appointment_reminder",
        schema = "elca",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_appointment_reminder_appointment_offset",
                        columnNames = {"appointment_id", "offset_minutes"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_appointment_reminder_status_remind_at",
                        columnList = "status, remind_at"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppointmentReminder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reminder_id", nullable = false)
    UUID reminderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "appointment_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_appointment_reminder_appointment")
    )
    MedicalAppointment appointment;

    @Column(name = "offset_minutes", nullable = false)
    Integer offsetMinutes;

    @Column(name = "remind_at", nullable = false)
    Instant remindAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    AppointmentReminderStatus status;

    @Column(name = "triggered_at")
    Instant triggeredAt;

    @Column(name = "cancelled_at")
    Instant cancelledAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;
}
