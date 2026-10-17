package com.elca.elcaconnect.medication.scheduler;

import com.elca.elcaconnect.medication.service.MedicationIntakeGenerationService;
import com.elca.elcaconnect.medication.service.MedicationIntakeMissedService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.medication.scheduler",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeScheduler {

    MedicationIntakeGenerationService generationService;
    MedicationIntakeMissedService missedService;
    Clock applicationClock;

    @Scheduled(cron = "${app.medication.scheduler.generation-cron:0 */5 * * * *}", zone = "UTC")
    @SchedulerLock(
            name = "medicationIntakeGenerationJob",
            lockAtMostFor = "PT10M",
            lockAtLeastFor = "PT5S"
    )
    public void generatePendingIntakes() {
        Instant currentTime = applicationClock.instant();
        int created = generationService.generatePendingIntakes(currentTime);
        log.info("Medication intake generation job completed. created={}", created);
    }

    @Scheduled(cron = "${app.medication.scheduler.missed-cron:30 */5 * * * *}", zone = "UTC")
    @SchedulerLock(
            name = "medicationIntakeMissedJob",
            lockAtMostFor = "PT10M",
            lockAtLeastFor = "PT5S"
    )
    public void markMissedIntakes() {
        Instant currentTime = applicationClock.instant();
        int updated = missedService.markOverdueIntakesAsMissed(currentTime);
        log.info("Medication intake missed job completed. updated={}", updated);
    }
}
