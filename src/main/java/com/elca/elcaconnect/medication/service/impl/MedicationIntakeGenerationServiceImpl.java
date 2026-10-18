package com.elca.elcaconnect.medication.service.impl;

import com.elca.elcaconnect.config.MedicationSchedulerProperties;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import com.elca.elcaconnect.medication.entity.MedicationSchedule;
import com.elca.elcaconnect.medication.repository.MedicationIntakeRepository;
import com.elca.elcaconnect.medication.repository.MedicationScheduleRepository;
import com.elca.elcaconnect.medication.service.MedicationIntakeGenerationService;
import com.elca.elcaconnect.medication.support.MedicationOccurrenceCalculator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeGenerationServiceImpl implements MedicationIntakeGenerationService {
    MedicationScheduleRepository medicationScheduleRepository;
    MedicationIntakeRepository medicationIntakeRepository;
    MedicationOccurrenceCalculator occurrenceCalculator;
    MedicationSchedulerProperties schedulerProperties;

    @Transactional
    @Override
    public int generatePendingIntakes(Instant currentTime) {
        Instant windowStart = currentTime.minus(schedulerProperties.getLookBack());
        Instant windowEnd = currentTime.plus(schedulerProperties.getLookAhead());

        int pageNumber = 0;
        int totalCreated = 0;

        Page<MedicationSchedule> schedulePage;

        do {
            schedulePage = findActiveSchedulePage(pageNumber);
            totalCreated += generateForSchedules(schedulePage.getContent(), windowStart, windowEnd);
            pageNumber++;

        } while (schedulePage.hasNext());

        return totalCreated;
    }

    private Page<MedicationSchedule> findActiveSchedulePage(int pageNumber) {
        return medicationScheduleRepository.findAllByStatusAndMedication_StatusOrderByScheduleIdAsc(
                        MedicationScheduleStatus.ACTIVE,
                        MedicationStatus.ACTIVE,
                        PageRequest.of(pageNumber, schedulerProperties.getBatchSize())
        );
    }

    private int generateForSchedules(List<MedicationSchedule> schedules, Instant windowStart, Instant windowEnd) {
        if (schedules.isEmpty()) {
            return 0;
        }

        List<UUID> scheduleIds = schedules.stream()
                .map(MedicationSchedule::getScheduleId)
                .toList();

        Set<IntakeOccurrenceKey> existingKeys = loadExistingKeys(scheduleIds, windowStart, windowEnd);

        List<MedicationIntake> newIntakes = buildMissingIntakes(schedules, existingKeys, windowStart, windowEnd);

        if (newIntakes.isEmpty()) {
            return 0;
        }

        medicationIntakeRepository.saveAllAndFlush(newIntakes);
        return newIntakes.size();
    }

    private List<MedicationIntake> buildMissingIntakes(List<MedicationSchedule> schedules, Set<IntakeOccurrenceKey> existingKeys,
                                                       Instant windowStart, Instant windowEnd) {

        List<MedicationIntake> newIntakes = new ArrayList<>();

        for (MedicationSchedule schedule : schedules) {
            List<Instant> occurrences = occurrenceCalculator.calculate(schedule, windowStart, windowEnd);

            for (Instant scheduledAt : occurrences) {
                IntakeOccurrenceKey occurrenceKey = new IntakeOccurrenceKey(schedule.getScheduleId(), scheduledAt);

                if (existingKeys.contains(occurrenceKey)) {
                    continue;
                }

                MedicationIntake newIntake = buildPendingIntake(schedule, scheduledAt);
                newIntakes.add(newIntake);
                existingKeys.add(occurrenceKey);
            }
        }

        return newIntakes;
    }

    private Set<IntakeOccurrenceKey> loadExistingKeys(Collection<UUID> scheduleIds, Instant windowStart, Instant windowEnd) {
        List<MedicationIntake> existingIntakes = medicationIntakeRepository
                .findAllBySchedule_ScheduleIdInAndScheduledAtBetween(scheduleIds, windowStart, windowEnd);

        Set<IntakeOccurrenceKey> existingKeys = new HashSet<>();

        for (MedicationIntake intake : existingIntakes) {
            IntakeOccurrenceKey key = new IntakeOccurrenceKey(intake.getSchedule().getScheduleId(), intake.getScheduledAt());
            existingKeys.add(key);
        }

        return existingKeys;
    }

    private MedicationIntake buildPendingIntake(MedicationSchedule schedule, Instant scheduledAt) {
        MedicationIntake intake = new MedicationIntake();
        intake.setSchedule(schedule);
        intake.setScheduledAt(scheduledAt);
        intake.setZoneId(schedule.getZoneId());
        intake.setDoseAmount(schedule.getDoseAmount());
        intake.setDoseUnit(schedule.getDoseUnit());
        intake.setStatus(MedicationIntakeStatus.PENDING);
        return intake;
    }

    private record IntakeOccurrenceKey(UUID scheduleId, Instant scheduledAt) {
    }
}
