package com.elca.elcaconnect.medication.repository;

import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import com.elca.elcaconnect.medication.entity.MedicationSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MedicationScheduleRepository extends JpaRepository<MedicationSchedule, UUID> {
    @EntityGraph(attributePaths = {"medication", "medication.elderProfile", "createdBy", "daysOfWeek"})
    Optional<MedicationSchedule> findByScheduleIdAndMedication_MedicationId(UUID scheduleId, UUID medicationId);


    @EntityGraph(attributePaths = {"medication", "medication.elderProfile", "createdBy", "daysOfWeek"})
    List<MedicationSchedule> findAllByMedication_MedicationIdOrderByScheduledTimeAscStartDateAsc(UUID medicationId);


    @EntityGraph(attributePaths = {"medication", "medication.elderProfile", "createdBy", "daysOfWeek"})
    List<MedicationSchedule> findAllByMedication_MedicationIdAndStatusOrderByScheduledTimeAscStartDateAsc(UUID medicationId, MedicationScheduleStatus status);

    @EntityGraph(attributePaths = {"medication"})
    Page<MedicationSchedule> findAllByStatusAndMedication_StatusOrderByScheduleIdAsc(MedicationScheduleStatus scheduleStatus,
                                                                                     MedicationStatus medicationStatus,
                                                                                     Pageable pageable);
}
