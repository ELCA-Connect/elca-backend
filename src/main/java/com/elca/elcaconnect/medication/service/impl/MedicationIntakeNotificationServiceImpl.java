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

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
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

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private static final int MAX_NOTIFICATION_TITLE_LENGTH = 200;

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

        Map<String, Object> data = buildNotificationData(intake, schedule, medication);

        CreateNotificationCommand command = new CreateNotificationCommand(
                        elderProfileId,
                        NotificationType.MEDICATION_REMINDER,
                        NotificationSeverity.INFO,
                        NotificationSourceType.MEDICATION_INTAKE,
                        intakeId,
                        deduplicationKey,
                        buildNotificationTitle(medication),
                        buildNotificationBody(intake, medication),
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

    private Map<String, Object> buildNotificationData(MedicationIntake intake, MedicationSchedule schedule,
                                                      Medication medication) {
        Map<String, Object> data = new LinkedHashMap<>();

        data.put("intakeId", intake.getIntakeId().toString());
        data.put("scheduleId", schedule.getScheduleId().toString());
        data.put("medicationId", medication.getMedicationId().toString());
        data.put("elderProfileId", medication.getElderProfile().getId().toString());
        data.put("scheduledAt", intake.getScheduledAt().toString());
        data.put("medicationName", medication.getName());
        data.put("elderName", medication.getElderProfile().getFullName());
        data.put("doseAmount", formatDecimal(intake.getDoseAmount()));
        data.put("doseUnit", intake.getDoseUnit());
        data.put("zoneId", intake.getZoneId());
        data.put("screen", "MEDICATION_INTAKE_DETAIL");

        return data;
    }

    private String buildNotificationTitle(Medication medication) {
        StringBuilder title = new StringBuilder()
                .append("Đến giờ uống ")
                .append(medication.getName().strip());

        if (medication.getStrengthValue() != null && medication.getStrengthUnit() != null
                && !medication.getStrengthUnit().isBlank()) {

            title.append(" ")
                    .append(formatDecimal(medication.getStrengthValue()))
                    .append(" ")
                    .append(medication.getStrengthUnit().strip());
        }

        return truncateTitle(title.toString());
    }

    private String buildNotificationBody(MedicationIntake intake, Medication medication) {
        String elderName = medication
                .getElderProfile()
                .getFullName()
                .strip();

        String localTime = formatScheduledTime(intake.getScheduledAt(), intake.getZoneId());

        return elderName
                + " · "
                + formatDecimal(intake.getDoseAmount())
                + " "
                + intake.getDoseUnit().strip()
                + " lúc "
                + localTime;
    }

    private String formatScheduledTime(Instant scheduledAt, String zoneId) {
        try {
            ZoneId resolvedZoneId = ZoneId.of(zoneId);
            return TIME_FORMATTER.format(scheduledAt.atZone(resolvedZoneId));

        } catch (DateTimeException exception) {
            return TIME_FORMATTER.format(scheduledAt.atZone(ZoneId.of("UTC"))) + " UTC";
        }
    }

    private String truncateTitle(String title) {
        if (title.length() <= MAX_NOTIFICATION_TITLE_LENGTH) {
            return title;
        }

        return title.substring(0, MAX_NOTIFICATION_TITLE_LENGTH);
    }

    private String formatDecimal(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }




}
