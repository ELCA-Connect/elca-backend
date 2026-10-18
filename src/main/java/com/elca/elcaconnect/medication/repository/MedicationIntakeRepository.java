package com.elca.elcaconnect.medication.repository;

import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
