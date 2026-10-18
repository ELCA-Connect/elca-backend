package com.elca.elcaconnect.medicalappointment.dto.request;

import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.medicalappointment.error.validation.MedicalAppointmentValidationCode.CANCELLATION_REASON_TOO_LONG;

public record MedicalAppointmentCancelRequest(
        @Size(max = 500, message = CANCELLATION_REASON_TOO_LONG)
        String cancellationReason
) {
}
