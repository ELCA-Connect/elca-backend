package com.elca.elcaconnect.medication.entity;

import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medication.enums.MedicationRecurrenceType;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "medication_schedule",
        schema = "elca",
        indexes = {
                @Index(
                        name = "idx_med_schedule_medication_status",
                        columnList = "medication_id, status"
                ),
                @Index(
                        name = "idx_med_schedule_status_time",
                        columnList = "status, scheduled_time"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MedicationSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "schedule_id", nullable = false, updatable = false)
    UUID scheduleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "medication_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_med_schedule_medication")
    )
    Medication medication;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by_user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_med_schedule_created_by_user")
    )
    AppUser createdBy;

    @Column(name = "dose_amount", nullable = false, precision = 10, scale = 2)
    BigDecimal doseAmount;

    @Column(name = "dose_unit", nullable = false, length = 30)
    String doseUnit;

    @Column(name = "scheduled_time", nullable = false)
    LocalTime scheduledTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_type", nullable = false, length = 20)
    MedicationRecurrenceType recurrenceType;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "medication_schedule_day",
            schema = "elca",
            joinColumns = @JoinColumn(
                    name = "schedule_id",
                    foreignKey = @ForeignKey(name = "fk_med_schedule_day_schedule")
            )
    )
    @Enumerated(EnumType.STRING)
    @BatchSize(size = 50)
    @Column(name = "day_of_week", nullable = false, length = 10)
    Set<DayOfWeek> daysOfWeek = new HashSet<>();

    @Column(name = "start_date", nullable = false)
    LocalDate startDate;

    @Column(name = "end_date")
    LocalDate endDate;

    @Column(name = "zone_id", nullable = false, length = 50)
    String zoneId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    MedicationScheduleStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    @Column(name = "archived_at")
    Instant archivedAt;
}
