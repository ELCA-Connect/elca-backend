package com.elca.elcaconnect.medication.scheduler;

import com.elca.elcaconnect.config.MedicationIntakeReminderProperties;
import com.elca.elcaconnect.medication.enums.MedicationIntakeReminderOutcome;
import com.elca.elcaconnect.medication.service.MedicationIntakeNotificationService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.medication.reminder.scheduler", name = "enabled", havingValue = "true")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeReminderScheduler {
    MedicationIntakeNotificationService reminderService;
    MedicationIntakeReminderProperties properties;

    @PostConstruct
    void logSchedulerConfiguration() {
        log.info("Medication intake reminder scheduler initialized. pollingDelay={}, batchSize={}",
                properties.getPollingDelay(),
                properties.getBatchSize()
        );
    }

    @Scheduled(fixedDelayString = "${app.medication.reminder.scheduler.polling-delay:PT30S}")
    @SchedulerLock(
            name = "medicationIntakeReminderScheduler",
            lockAtMostFor = "PT4M",
            lockAtLeastFor = "PT1S"
    )
    public void triggerDueMedicationReminders() {
        List<UUID> intakeIds = reminderService.findDueIntakeIds(Instant.now(), properties.getBatchSize());

        if (intakeIds.isEmpty()) {
            return;
        }

        int triggeredCount = 0;
        int ignoredCount = 0;
        int failedCount = 0;

        for (UUID intakeId : intakeIds) {
            try {
                MedicationIntakeReminderOutcome outcome = reminderService.processReminder(intakeId);

                switch (outcome) {
                    case TRIGGERED -> triggeredCount++;
                    case ALREADY_PROCESSED, IGNORED -> ignoredCount++;
                }

            } catch (RuntimeException exception) {
                failedCount++;

                log.error(
                        "Failed to process medication intake reminder. intakeId={}",
                        intakeId,
                        exception
                );
            }
        }

        log.info(
                "Medication intake reminder job completed. triggered={}, ignored={}, failed={}",
                triggeredCount,
                ignoredCount,
                failedCount
        );
    }
}
