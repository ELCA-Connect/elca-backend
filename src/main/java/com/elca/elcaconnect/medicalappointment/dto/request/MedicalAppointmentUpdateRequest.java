package com.elca.elcaconnect.medicalappointment.dto.request;

import jakarta.validation.constraints.*;
import java.time.Instant;
import static com.elca.elcaconnect.medicalappointment.error.validation.MedicalAppointmentValidationCode.*;

public record MedicalAppointmentUpdateRequest(
        @Pattern(regexp = ".*\\S.*", message = TITLE_REQUIRED)
        @Size(max = 150, message = TITLE_TOO_LONG)
        String title,

        @Size(max = 100, message = APPOINTMENT_TYPE_TOO_LONG)
        String appointmentType,

        @Size(max = 500, message = REASON_TOO_LONG)
        String reason,

        @Size(max = 150, message = DOCTOR_NAME_TOO_LONG)
        String doctorName,

        @Size(max = 150, message = SPECIALTY_TOO_LONG)
        String specialty,

        @Size(max = 200, message = FACILITY_NAME_TOO_LONG)
        String facilityName,

        @Size(max = 500, message = FACILITY_ADDRESS_TOO_LONG)
        String facilityAddress,

        @Size(max = 20, message = FACILITY_PHONE_TOO_LONG)
        @Pattern(regexp = "^(?:\\s*|\\+?[0-9]{8,15})$", message = FACILITY_PHONE_INVALID)
        String facilityPhone,

        @Future(message = APPOINTMENT_AT_MUST_BE_FUTURE)
        Instant appointmentAt,

        @Pattern(regexp = ".*\\S.*", message = ZONE_ID_REQUIRED)
        @Size(max = 50, message = ZONE_ID_TOO_LONG)
        String zoneId,

        @Min(value = 5, message = DURATION_INVALID)
        @Max(value = 1440, message = DURATION_INVALID)
        Integer estimatedDurationMinutes,

        Boolean clearEstimatedDuration,

        @Size(max = 2000, message = NOTES_TOO_LONG)
        String notes
) {
}
