package com.elca.elcaconnect.medication.dto.request;

import com.elca.elcaconnect.medication.enums.MedicationRecurrenceType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static com.elca.elcaconnect.medication.error.validation.MedicationScheduleValidationCode.*;
public record MedicationScheduleCreationRequest(
        @NotNull(message = DOSE_AMOUNT_REQUIRED)
        @DecimalMin(value = "0.01", message = DOSE_AMOUNT_INVALID)
        @Digits(integer = 8, fraction = 2, message = DOSE_AMOUNT_PRECISION_INVALID)
        BigDecimal doseAmount,

        @NotBlank(message = DOSE_UNIT_REQUIRED)
        @Size(max = 30, message = DOSE_UNIT_TOO_LONG)
        String doseUnit,

        @NotNull(message = SCHEDULED_TIME_REQUIRED)
        @JsonFormat(pattern = "HH:mm")
        LocalTime scheduledTime,

        @NotNull(message = RECURRENCE_TYPE_REQUIRED)
        MedicationRecurrenceType recurrenceType,

        @Size(max = 7, message = DAYS_OF_WEEK_TOO_MANY)
        Set<DayOfWeek> daysOfWeek,

        @NotNull(message = START_DATE_REQUIRED)
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate,

        @Pattern(regexp = ".*\\S.*", message = ZONE_ID_INVALID)
        @Size(max = 50, message = ZONE_ID_TOO_LONG)
        String zoneId
) {
}
