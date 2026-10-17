package com.elca.elcaconnect.medication.dto.request;

import com.elca.elcaconnect.medication.enums.MedicationRecurrenceType;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static com.elca.elcaconnect.medication.error.validation.MedicationScheduleValidationCode.*;

public record MedicationScheduleUpdateRequest(
        @DecimalMin(value = "0.01", message = DOSE_AMOUNT_INVALID)
        @Digits(integer = 8, fraction = 2, message = DOSE_AMOUNT_PRECISION_INVALID)
        BigDecimal doseAmount,

        @Pattern(regexp = ".*\\S.*", message = DOSE_UNIT_INVALID)
        @Size(max = 30, message = DOSE_UNIT_TOO_LONG)
        String doseUnit,

        @JsonFormat(pattern = "HH:mm")
        LocalTime scheduledTime,

        MedicationRecurrenceType recurrenceType,

        @Size(max = 7, message = DAYS_OF_WEEK_TOO_MANY)
        Set<DayOfWeek> daysOfWeek,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate,

        Boolean clearEndDate,

        @Pattern(regexp = ".*\\S.*", message = ZONE_ID_INVALID)
        @Size(max = 50, message = ZONE_ID_TOO_LONG)
        String zoneId,

        MedicationScheduleStatus status
) {
}
