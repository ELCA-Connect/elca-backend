package com.elca.elcaconnect.medication.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import static com.elca.elcaconnect.medication.error.validation.MedicationValidationCode.*;

public record MedicationCreationRequest(
        @NotBlank(message = MEDICATION_NAME_REQUIRED)
        @Size(max = 200, message = MEDICATION_NAME_TOO_LONG)
        String name,

        @DecimalMin(value = "0.01", message = MEDICATION_STRENGTH_INVALID)
        @Digits(integer = 9, fraction = 3, message = MEDICATION_STRENGTH_INVALID)
        BigDecimal strengthValue,

        @Size(max = 30, message = MEDICATION_STRENGTH_UNIT_TOO_LONG)
        String strengthUnit,

        @Size(max = 50, message = MEDICATION_FORM_TOO_LONG)
        String form,

        @Size(max = 255, message = MEDICATION_PURPOSE_TOO_LONG)
        String purpose,

        @Size(max = 2000, message = MEDICATION_INSTRUCTIONS_TOO_LONG)
        String instructions,

        @Size(max = 200, message = MEDICATION_PRESCRIBED_BY_TOO_LONG)
        String prescribedBy,

        @Size(max = 2000, message = MEDICATION_NOTES_TOO_LONG)
        String notes
) {
}
