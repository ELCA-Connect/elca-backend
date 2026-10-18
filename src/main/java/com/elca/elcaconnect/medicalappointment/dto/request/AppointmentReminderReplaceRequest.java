package com.elca.elcaconnect.medicalappointment.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.UniqueElements;

import java.util.List;

import static com.elca.elcaconnect.medicalappointment.error.validation.AppointmentReminderValidationCode.*;

public record AppointmentReminderReplaceRequest(
        @NotEmpty(message = OFFSETS_REQUIRED)
        @Size(max = 20, message = TOO_MANY_OFFSETS)
        @UniqueElements(message = OFFSETS_DUPLICATED)
        List<
                @NotNull(message = "OFFSET_REQUIRED")
                @Positive(message = "OFFSET_INVALID")
                        Integer
                > offsetMinutes
) {
}
