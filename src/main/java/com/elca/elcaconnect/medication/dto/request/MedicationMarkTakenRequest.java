package com.elca.elcaconnect.medication.dto.request;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Instant;

import static com.elca.elcaconnect.medication.error.validation.MedicationIntakeValidationCode.*;

public record MedicationMarkTakenRequest(
        @PastOrPresent(message = TAKEN_AT_FUTURE)
        Instant takenAt,

        @Size(max = 1000, message = NOTES_TOO_LONG)
        String notes
) {
}
