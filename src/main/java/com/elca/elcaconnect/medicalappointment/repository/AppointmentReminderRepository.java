package com.elca.elcaconnect.medicalappointment.repository;

import com.elca.elcaconnect.medicalappointment.entity.AppointmentReminder;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
import jakarta.persistence.LockModeType;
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
public interface AppointmentReminderRepository extends JpaRepository<AppointmentReminder, UUID> {
    @EntityGraph(attributePaths = "appointment") List<AppointmentReminder>
    findAllByAppointment_AppointmentIdOrderByOffsetMinutesDesc(UUID appointmentId);

    @EntityGraph(attributePaths = "appointment") List<AppointmentReminder>
    findAllByAppointment_AppointmentIdAndStatusOrderByOffsetMinutesDesc(UUID appointmentId, AppointmentReminderStatus status);

    @EntityGraph(attributePaths = "appointment") List<AppointmentReminder>
    findAllByAppointment_AppointmentIdAndStatusInOrderByOffsetMinutesDesc(UUID appointmentId, Collection<AppointmentReminderStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"appointment", "appointment.elderProfile"})
    @Query("""
        SELECT reminder
        FROM AppointmentReminder reminder
        WHERE reminder.reminderId = :reminderId
        """)
    Optional<AppointmentReminder> findByIdForProcessing(@Param("reminderId") UUID reminderId);

    @Query("""
            SELECT reminder.reminderId
            FROM AppointmentReminder reminder
            WHERE reminder.status = :status
              AND reminder.remindAt <= :currentTime
            ORDER BY reminder.remindAt ASC
            """)
    Slice<UUID> findDueReminderIds(@Param("status") AppointmentReminderStatus status,
                                   @Param("currentTime") Instant currentTime, Pageable pageable);
}
