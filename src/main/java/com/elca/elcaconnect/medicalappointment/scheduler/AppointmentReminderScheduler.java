package com.elca.elcaconnect.medicalappointment.scheduler;

import com.elca.elcaconnect.config.AppointmentReminderSchedulerProperties;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderProcessOutcome;
import com.elca.elcaconnect.medicalappointment.service.AppointmentReminderNotificationService;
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
@ConditionalOnProperty(prefix = "app.appointment.reminder.scheduler", name = "enabled", havingValue = "true")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppointmentReminderScheduler {
    AppointmentReminderNotificationService notificationService;
    AppointmentReminderSchedulerProperties properties;

    @Scheduled(fixedDelayString = "${app.appointment.reminder.scheduler.polling-delay:PT30S}")
    @SchedulerLock(
            name = "appointmentReminderScheduler",
            lockAtMostFor = "PT4M",
            lockAtLeastFor = "PT1S"
    )
    public void triggerDueReminders() {
        List<UUID> reminderIds = notificationService.findDueReminderIds(Instant.now(), properties.getBatchSize());

        if (reminderIds.isEmpty()) {
            return;
        }

        int triggeredCount = 0;
        int cancelledCount = 0;
        int ignoredCount = 0;
        int failedCount = 0;

        for (UUID reminderId : reminderIds) {
            try {
                AppointmentReminderProcessOutcome outcome = notificationService.processReminder(reminderId);

                switch (outcome) {
                    case TRIGGERED -> triggeredCount++;

                    case CANCELLED -> cancelledCount++;

                    case ALREADY_PROCESSED, IGNORED -> ignoredCount++;
                }

            } catch (RuntimeException exception) {
                failedCount++;
                log.error("Failed to process appointment reminder. reminderId={}", reminderId, exception);
            }
        }

        log.info("Appointment reminder job completed. triggered={}, cancelled={}, ignored={}, failed={}",
                triggeredCount,
                cancelledCount,
                ignoredCount,
                failedCount
        );
    }

    @PostConstruct
    void logSchedulerConfiguration() {
        log.info(
                "Appointment reminder scheduler initialized. enabled={}, pollingDelay={}, batchSize={}",
                properties.isEnabled(),
                properties.getPollingDelay(),
                properties.getBatchSize()
        );
    }
}
