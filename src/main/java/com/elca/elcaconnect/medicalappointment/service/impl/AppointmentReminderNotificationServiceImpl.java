package com.elca.elcaconnect.medicalappointment.service.impl;

import com.elca.elcaconnect.medicalappointment.entity.AppointmentReminder;
import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
import com.elca.elcaconnect.medicalappointment.repository.AppointmentReminderRepository;
import com.elca.elcaconnect.medicalappointment.service.AppointmentReminderNotificationService;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderProcessOutcome;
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
public class AppointmentReminderNotificationServiceImpl implements AppointmentReminderNotificationService {
    AppointmentReminderRepository reminderRepository;
    NotificationCreationService notificationCreationService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AppointmentReminderProcessOutcome processReminder(UUID reminderId) {
        AppointmentReminder reminder = reminderRepository
                .findByIdForProcessing(reminderId)
                .orElse(null);

        /*
         * Reminder có thể đã bị xóa sau khi scheduler
         * lấy danh sách ID cần xử lý.
         */
        if (reminder == null) {
            return AppointmentReminderProcessOutcome.IGNORED;
        }

        /*
         * Chỉ reminder PENDING mới được xử lý.
         * Việc kiểm tra này giúp scheduler chạy idempotent.
         */
        if (reminder.getStatus() != AppointmentReminderStatus.PENDING) {
            return AppointmentReminderProcessOutcome.ALREADY_PROCESSED;
        }

        Instant currentTime = Instant.now();
        Instant remindAt = reminder.getRemindAt();

        /*
         * remindAt có thể vừa được thay đổi sau khi
         * scheduler lấy danh sách ID.
         */
        if (remindAt.isAfter(currentTime)) {
            return AppointmentReminderProcessOutcome.IGNORED;
        }

        MedicalAppointment appointment = reminder.getAppointment();

        /*
         * Appointment không còn ở trạng thái SCHEDULED
         * thì reminder không cần được gửi nữa.
         */
        if (appointment.getStatus() != MedicalAppointmentStatus.SCHEDULED) {

            reminder.setStatus(AppointmentReminderStatus.CANCELLED);
            reminder.setTriggeredAt(null);
            reminder.setCancelledAt(currentTime);
            reminderRepository.saveAndFlush(reminder);
            return AppointmentReminderProcessOutcome.CANCELLED;
        }

        UUID reminderIdValue = reminder.getReminderId();
        UUID appointmentId = appointment.getAppointmentId();
        UUID elderProfileId = appointment.getElderProfile().getId();

        Map<String, Object> data = buildNotificationData(
                reminderIdValue,
                appointmentId,
                elderProfileId,
                appointment.getAppointmentAt(),
                remindAt
        );

        /*
         * Phải chứa cả reminderId và remindAt.
         *
         * Nếu appointment thay đổi giờ:
         * TRIGGERED -> PENDING
         *
         * remindAt mới sẽ tạo ra deduplicationKey mới.
         */
        String deduplicationKey = "APPOINTMENT_REMINDER:" + reminderIdValue
                        + ":"
                        + remindAt.toEpochMilli();

        CreateNotificationCommand command = new CreateNotificationCommand(
                        elderProfileId,
                        NotificationType.APPOINTMENT_REMINDER,
                        NotificationSeverity.INFO,
                        NotificationSourceType.APPOINTMENT_REMINDER,
                        reminderIdValue,
                        deduplicationKey,
                        "Upcoming medical appointment",
                        "An upcoming medical appointment is scheduled.",
                        data,
                        currentTime
                );

        /*
         * Service này tạo:
         * - notification;
         * - IN_APP delivery;
         * - PUSH delivery;
         * - delivery cho tất cả thành viên đang quản lý elder.
         */
        notificationCreationService.createForElder(command);

        /*
         * Chỉ chuyển thành TRIGGERED sau khi notification
         * và notification delivery được tạo thành công.
         *
         * Nếu createForElder ném exception, transaction rollback
         * và reminder vẫn giữ trạng thái PENDING.
         */
        reminder.setStatus(AppointmentReminderStatus.TRIGGERED);
        reminder.setTriggeredAt(currentTime);
        reminder.setCancelledAt(null);
        reminderRepository.saveAndFlush(reminder);

        return AppointmentReminderProcessOutcome.TRIGGERED;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> findDueReminderIds(Instant currentTime, int batchSize) {
        return reminderRepository
                .findDueReminderIds(AppointmentReminderStatus.PENDING, currentTime, PageRequest.of(0, batchSize))
                .getContent();
    }

    private Map<String, Object> buildNotificationData(UUID reminderId, UUID appointmentId, UUID elderProfileId,
                                                      Instant appointmentAt, Instant remindAt) {
        Map<String, Object> data = new LinkedHashMap<>();

        data.put("reminderId", reminderId.toString());
        data.put("appointmentId", appointmentId.toString());
        data.put("elderProfileId", elderProfileId.toString());
        data.put("screen", "APPOINTMENT_DETAIL");
        data.put("remindAt", remindAt.toString());

        if (appointmentAt != null) {
            data.put("appointmentAt", appointmentAt.toString());
        }

        return data;
    }
}
