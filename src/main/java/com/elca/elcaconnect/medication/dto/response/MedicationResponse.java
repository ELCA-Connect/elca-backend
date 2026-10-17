package com.elca.elcaconnect.medication.dto.response;

import com.elca.elcaconnect.medication.enums.MedicationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MedicationResponse(
        UUID medicationId,
        UUID elderProfileId,
        UUID createdByUserId,
        String name,
        BigDecimal strengthValue,
        String strengthUnit,
        String form,
        String purpose,
        String instructions,
        String prescribedBy,
        String notes,
        MedicationStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt
) {
}
