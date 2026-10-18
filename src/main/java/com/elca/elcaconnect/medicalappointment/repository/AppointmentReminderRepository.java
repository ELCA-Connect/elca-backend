package com.elca.elcaconnect.medicalappointment.repository;

import com.elca.elcaconnect.medicalappointment.entity.AppointmentReminder;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentReminderRepository extends JpaRepository<AppointmentReminder, UUID> {
    @EntityGraph(attributePaths = "appointment") List<AppointmentReminder>
    findAllByAppointment_AppointmentIdOrderByOffsetMinutesDesc(UUID appointmentId);

    @EntityGraph(attributePaths = "appointment") List<AppointmentReminder>
    findAllByAppointment_AppointmentIdAndStatusOrderByOffsetMinutesDesc(UUID appointmentId, AppointmentReminderStatus status);

    @EntityGraph(attributePaths = "appointment") List<AppointmentReminder>
    findAllByAppointment_AppointmentIdAndStatusInOrderByOffsetMinutesDesc(UUID appointmentId, Collection<AppointmentReminderStatus> statuses);

}
