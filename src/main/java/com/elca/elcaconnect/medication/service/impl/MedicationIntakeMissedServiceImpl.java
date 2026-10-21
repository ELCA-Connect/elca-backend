package com.elca.elcaconnect.medication.service.impl;

import com.elca.elcaconnect.config.MedicationSchedulerProperties;
import com.elca.elcaconnect.medication.enums.MedicationIntakeResolutionSource;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import com.elca.elcaconnect.medication.repository.MedicationIntakeRepository;
import com.elca.elcaconnect.medication.service.MedicationIntakeMissedService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeMissedServiceImpl implements MedicationIntakeMissedService {
    MedicationIntakeRepository medicationIntakeRepository;
    MedicationSchedulerProperties schedulerProperties;

    @Transactional
    @Override
    public int markOverdueIntakesAsMissed(Instant currentTime) {
        Instant cutoffTime = currentTime.minus(schedulerProperties.getMissedAfter());
        int totalUpdated = 0;

        while (true) {
            List<MedicationIntake> overdueIntakes = findNextOverdueBatch(cutoffTime);

            if (overdueIntakes.isEmpty()) {
                break;
            }

            markAsMissed(overdueIntakes, currentTime);

            medicationIntakeRepository.saveAllAndFlush(overdueIntakes);
            totalUpdated += overdueIntakes.size();
        }

        return totalUpdated;
    }

    private List<MedicationIntake> findNextOverdueBatch(Instant cutoffTime) {
        Page<MedicationIntake> intakePage = medicationIntakeRepository
                .findAllByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
                                MedicationIntakeStatus.PENDING,
                                cutoffTime,
                                PageRequest.of(0, schedulerProperties.getBatchSize())
                );

        return intakePage.getContent();
    }

    private void markAsMissed(List<MedicationIntake> intakes, Instant resolvedAt) {
        for (MedicationIntake intake : intakes) {
            intake.setStatus(MedicationIntakeStatus.MISSED);
            intake.setTakenAt(null);
            intake.setResolvedAt(resolvedAt);
            intake.setResolvedBy(null);
            intake.setResolutionSource(MedicationIntakeResolutionSource.SYSTEM);
        }
    }
}
