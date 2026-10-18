package com.elca.elcaconnect.medicalappointment.dto.response;

import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;

import java.time.Instant;
import java.util.UUID;

public record AppointmentReminderResponse(
        UUID reminderId,
        UUID appointmentId,
        Integer offsetMinutes,
        Instant remindAt,
        AppointmentReminderStatus status,
        Instant triggeredAt,
        Instant cancelledAt,
        Instant createdAt,
        Instant updatedAt
) {
}
