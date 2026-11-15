package com.elca.elcaconnect.medication.repository;

import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MedicationIntakeRepository extends JpaRepository<MedicationIntake, UUID> {
    @EntityGraph(attributePaths = {"schedule", "schedule.medication", "schedule.medication.elderProfile", "resolvedBy"})
    Optional<MedicationIntake> findByIntakeId(UUID intakeId);

    @EntityGraph(attributePaths = {"schedule", "schedule.medication", "schedule.medication.elderProfile", "resolvedBy"})
    Page<MedicationIntake> findAllBySchedule_Medication_MedicationIdOrderByScheduledAtDesc(UUID medicationId, Pageable pageable);

    @EntityGraph(attributePaths = {"schedule", "schedule.medication", "schedule.medication.elderProfile", "resolvedBy"})
    Page<MedicationIntake> findAllBySchedule_Medication_MedicationIdAndStatusOrderByScheduledAtDesc(UUID medicationId,
                                                                                                    MedicationIntakeStatus status,
                                                                                                    Pageable pageable);

    @EntityGraph(attributePaths = {"schedule"})
    List<MedicationIntake> findAllBySchedule_ScheduleIdInAndScheduledAtBetween(Collection<UUID> scheduleIds, Instant from,
                                                                               Instant to);

    Page<MedicationIntake> findAllByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(MedicationIntakeStatus status,
                                                                                           Instant scheduledAt,
                                                                                           Pageable pageable);


    @Query("""
        SELECT intake.intakeId
        FROM MedicationIntake intake
        WHERE intake.status = :status
          AND intake.reminderTriggeredAt IS NULL
          AND intake.scheduledAt <= :currentTime
        ORDER BY intake.scheduledAt ASC
        """)
    Slice<UUID> findDueReminderIntakeIds(@Param("status") MedicationIntakeStatus status,
                                         @Param("currentTime") Instant currentTime,
                                         Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"schedule", "schedule.medication", "schedule.medication.elderProfile"})
    @Query("""
        SELECT intake
        FROM MedicationIntake intake
        WHERE intake.intakeId = :intakeId
        """)
    Optional<MedicationIntake> findByIdForReminderProcessing(@Param("intakeId") UUID intakeId);

    @EntityGraph(attributePaths = {"schedule", "schedule.medication", "schedule.medication.elderProfile", "resolvedBy"})
    Page<MedicationIntake>
    findAllBySchedule_Medication_ElderProfile_IdAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
            UUID elderProfileId,
            Instant from,
            Instant to,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"schedule", "schedule.medication", "schedule.medication.elderProfile", "resolvedBy"})
    Page<MedicationIntake>
    findAllBySchedule_Medication_ElderProfile_IdAndScheduledAtGreaterThanEqualAndScheduledAtLessThanAndStatusOrderByScheduledAtAsc(
            UUID elderProfileId,
            Instant from,
            Instant to,
            MedicationIntakeStatus status,
            Pageable pageable
    );
}
