package com.elca.elcaconnect.medicalappointment.dto.response;

import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;

import java.time.Instant;
import java.util.UUID;

public record MedicalAppointmentResponse(
        UUID appointmentId,
        UUID elderProfileId,
        UUID createdByUserId,
        String title,
        String appointmentType,
        String reason,
        String doctorName,
        String specialty,
        String facilityName,
        String facilityAddress,
        String facilityPhone,
        Instant appointmentAt,
        String zoneId,
        Integer estimatedDurationMinutes,
        String notes,
        MedicalAppointmentStatus status,
        Instant completedAt,
        Instant cancelledAt,
        String cancellationReason,
        Instant createdAt,
        Instant updatedAt
) {
}
