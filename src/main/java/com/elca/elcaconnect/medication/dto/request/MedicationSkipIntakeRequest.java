package com.elca.elcaconnect.medication.dto.request;

import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.medication.error.validation.MedicationIntakeValidationCode.NOTES_TOO_LONG;

public record MedicationSkipIntakeRequest(
        @Size(max = 1000, message = NOTES_TOO_LONG)
        String notes
) {
}
