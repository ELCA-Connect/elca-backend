package com.elca.elcaconnect.medicalappointment.entity;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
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
@NoArgsConstructor
@Table(
        name = "medical_appointment",
        schema = "elca",
        indexes = {
                @Index(
                        name = "idx_medical_appointment_elder_time",
                        columnList = "elder_profile_id, appointment_at"
                ),
                @Index(
                        name = "idx_medical_appointment_elder_status_time",
                        columnList = "elder_profile_id, status, appointment_at"
                ),
                @Index(
                        name = "idx_medical_appointment_created_by",
                        columnList = "created_by_user_id"
                )
        }
)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MedicalAppointment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "appointment_id", nullable = false, updatable = false)
    UUID appointmentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "elder_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_medical_appointment_elder_profile")
    )
    ElderProfile elderProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by_user_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_medical_appointment_created_by")
    )
    AppUser createdBy;

    @Column(name = "title", nullable = false, length = 150)
    String title;

    @Column(name = "appointment_type", length = 100)
    String appointmentType;

    @Column(name = "reason", length = 500)
    String reason;

    @Column(name = "doctor_name", length = 150)
    String doctorName;

    @Column(name = "specialty", length = 150)
    String specialty;

    @Column(name = "facility_name", length = 200)
    String facilityName;

    @Column(name = "facility_address", length = 500)
    String facilityAddress;

    @Column(name = "facility_phone", length = 20)
    String facilityPhone;

    @Column(name = "appointment_at", nullable = false)
    Instant appointmentAt;

    @Column(name = "zone_id", nullable = false, length = 50)
    String zoneId;

    @Column(name = "estimated_duration_minutes")
    Integer estimatedDurationMinutes;

    @Column(name = "notes", length = 2000)
    String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    MedicalAppointmentStatus status;

    @Column(name = "completed_at")
    Instant completedAt;

    @Column(name = "cancelled_at")
    Instant cancelledAt;

    @Column(name = "cancellation_reason", length = 500)
    String cancellationReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;
}
