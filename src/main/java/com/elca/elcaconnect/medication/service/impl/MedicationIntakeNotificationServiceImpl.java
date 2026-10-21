package com.elca.elcaconnect.medication.service.impl;

import com.elca.elcaconnect.medication.entity.Medication;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import com.elca.elcaconnect.medication.entity.MedicationSchedule;
import com.elca.elcaconnect.medication.enums.MedicationIntakeReminderOutcome;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.repository.MedicationIntakeRepository;
import com.elca.elcaconnect.medication.service.MedicationIntakeNotificationService;
import com.elca.elcaconnect.notification.enums.NotificationSeverity;
import com.elca.elcaconnect.notification.enums.NotificationSourceType;
import com.elca.elcaconnect.notification.enums.NotificationType;
import com.elca.elcaconnect.notification.service.NotificationCreationService;
import com.elca.elcaconnect.notification.service.command.CreateNotificationCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeNotificationServiceImpl implements MedicationIntakeNotificationService {
    MedicationIntakeRepository intakeRepository;
    NotificationCreationService notificationCreationService;

    @Override
    @Transactional(readOnly = true)
    public List<UUID> findDueIntakeIds(Instant currentTime, int batchSize) {
        return intakeRepository.findDueReminderIntakeIds(MedicationIntakeStatus.PENDING, currentTime,
                        PageRequest.of(0, batchSize)).getContent();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public MedicationIntakeReminderOutcome processReminder(UUID intakeId) {
        MedicationIntake intake = intakeRepository
                .findByIdForReminderProcessing(intakeId)
                .orElse(null);

        if (intake == null) {
            return MedicationIntakeReminderOutcome.IGNORED;
        }

        if (intake.getStatus() != MedicationIntakeStatus.PENDING) {
            return MedicationIntakeReminderOutcome.IGNORED;
        }

        /*
         * Notification cho intake này đã được tạo.
         */
        if (intake.getReminderTriggeredAt() != null) {
            return MedicationIntakeReminderOutcome.ALREADY_PROCESSED;
        }

        Instant currentTime = Instant.now();
        Instant scheduledAt = intake.getScheduledAt();

        /*
         * scheduledAt có thể đã được thay đổi trong lúc
         * scheduler đang xử lý danh sách.
         */
        if (scheduledAt.isAfter(currentTime)) {
            return MedicationIntakeReminderOutcome.IGNORED;
        }

        MedicationSchedule schedule = intake.getSchedule();
        Medication medication = schedule.getMedication();

        UUID scheduleId = schedule.getScheduleId();
        UUID medicationId = medication.getMedicationId();
        UUID elderProfileId = medication.getElderProfile().getId();

        /*
         * scheduledAt được thêm vào deduplication key.
         * Scheduler chạy lại với cùng intake và cùng scheduledAt
         * sẽ không tạo notification trùng.
         */
        String deduplicationKey = "MEDICATION_REMINDER:"
                        + intakeId
                        + ":"
                        + scheduledAt.toEpochMilli();

        Map<String, Object> data = buildNotificationData(
                        intakeId,
                        scheduleId,
                        medicationId,
                        elderProfileId,
                        scheduledAt
                );

        CreateNotificationCommand command = new CreateNotificationCommand(
                        elderProfileId,
                        NotificationType.MEDICATION_REMINDER,
                        NotificationSeverity.INFO,
                        NotificationSourceType.MEDICATION_INTAKE,
                        intakeId,
                        deduplicationKey,
                        "Medication reminder",
                        "It is time to take the scheduled medication.",
                        data,
                        currentTime
                );

        notificationCreationService.createForElder(command);

        /*
         * Chỉ đánh dấu đã trigger sau khi notification và
         * notification delivery được tạo thành công.
         */
        intake.setReminderTriggeredAt(currentTime);
        intakeRepository.saveAndFlush(intake);

        return MedicationIntakeReminderOutcome.TRIGGERED;
    }

    private Map<String, Object> buildNotificationData(UUID intakeId, UUID scheduleId, UUID medicationId,
                                                      UUID elderProfileId, Instant scheduledAt) {
        Map<String, Object> data = new LinkedHashMap<>();

        data.put("intakeId", intakeId.toString());
        data.put("scheduleId", scheduleId.toString());
        data.put("medicationId", medicationId.toString());
        data.put("elderProfileId", elderProfileId.toString());
        data.put("scheduledAt", scheduledAt.toString());
        data.put("screen", "MEDICATION_INTAKE_DETAIL");

        return data;
    }
}
