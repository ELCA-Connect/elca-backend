package com.elca.elcaconnect.medication.support;

import com.elca.elcaconnect.medication.enums.MedicationRecurrenceType;
import com.elca.elcaconnect.medication.entity.MedicationSchedule;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class MedicationOccurrenceCalculator {

    public List<Instant> calculate(MedicationSchedule schedule, Instant windowStart, Instant windowEnd) {
        ZoneId zoneId = ZoneId.of(schedule.getZoneId());

        LocalDate windowStartDate = windowStart.atZone(zoneId).toLocalDate();

        LocalDate windowEndDate = windowEnd.atZone(zoneId).toLocalDate();

        LocalDate effectiveStartDate = laterDate(schedule.getStartDate(), windowStartDate);

        LocalDate effectiveEndDate = earlierDate(schedule.getEndDate(), windowEndDate);

        if (effectiveEndDate.isBefore(effectiveStartDate)) {
            return List.of();
        }

        List<Instant> occurrences = new ArrayList<>();
        LocalDate currentDate = effectiveStartDate;

        while (!currentDate.isAfter(effectiveEndDate)) {
            if (isScheduledOnDate(schedule, currentDate)) {
                ZonedDateTime scheduledDateTime = currentDate.atTime(schedule.getScheduledTime()).atZone(zoneId);
                Instant scheduledAt = scheduledDateTime.toInstant();

                boolean insideWindow = !scheduledAt.isBefore(windowStart) && !scheduledAt.isAfter(windowEnd);

                if (insideWindow) {
                    occurrences.add(scheduledAt);
                }
            }

            currentDate = currentDate.plusDays(1);
        }

        return occurrences;
    }

    private boolean isScheduledOnDate(MedicationSchedule schedule, LocalDate date) {
        if (schedule.getRecurrenceType() == MedicationRecurrenceType.DAILY) {
            return true;
        }

        if (schedule.getRecurrenceType() == MedicationRecurrenceType.WEEKLY) {
            return schedule.getDaysOfWeek() != null
                    && schedule.getDaysOfWeek().contains(date.getDayOfWeek());
        }
        return false;
    }

    private LocalDate laterDate(LocalDate first, LocalDate second) {
        return first.isAfter(second) ? first : second;
    }

    private LocalDate earlierDate(LocalDate first, LocalDate second) {
        if (first == null) {
            return second;
        }
        return first.isBefore(second) ? first : second;
    }
}
