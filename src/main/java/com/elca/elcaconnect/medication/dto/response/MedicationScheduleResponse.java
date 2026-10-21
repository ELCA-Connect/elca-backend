package com.elca.elcaconnect.medication.dto.response;

import com.elca.elcaconnect.medication.enums.MedicationRecurrenceType;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;
public record MedicationScheduleResponse(
        UUID scheduleId,
        UUID medicationId,
        String medicationName,
        UUID createdByUserId,
        BigDecimal doseAmount,
        String doseUnit,
        @JsonFormat(pattern = "HH:mm")
        LocalTime scheduledTime,

        MedicationRecurrenceType recurrenceType,
        Set<DayOfWeek> daysOfWeek,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate,

        String zoneId,
        MedicationScheduleStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt
) {
}
