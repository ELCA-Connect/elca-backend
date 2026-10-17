package com.elca.elcaconnect.medication.dto.response;

import com.elca.elcaconnect.medication.enums.MedicationIntakeResolutionSource;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MedicationIntakeResponse(
        UUID intakeId,
        UUID scheduleId,
        UUID medicationId,
        String medicationName,
        UUID elderProfileId,
        Instant scheduledAt,
        String zoneId,
        BigDecimal doseAmount,
        String doseUnit,
        MedicationIntakeStatus status,
        Instant takenAt,
        Instant resolvedAt,
        UUID resolvedByUserId,
        MedicationIntakeResolutionSource resolutionSource,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
