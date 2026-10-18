package com.elca.elcaconnect.medicalappointment.service.impl;

import com.elca.elcaconnect.medicalappointment.entity.AppointmentReminder;
import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
import com.elca.elcaconnect.medicalappointment.repository.AppointmentReminderRepository;
import com.elca.elcaconnect.medicalappointment.service.AppointmentReminderLifecycleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppointmentReminderLifecycleServiceImpl implements AppointmentReminderLifecycleService {
    AppointmentReminderRepository reminderRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void rescheduleReminders(MedicalAppointment appointment) {
        List<AppointmentReminder> reminders = reminderRepository
                .findAllByAppointment_AppointmentIdAndStatusInOrderByOffsetMinutesDesc(appointment.getAppointmentId(),
                                EnumSet.of(AppointmentReminderStatus.PENDING, AppointmentReminderStatus.TRIGGERED));

        if (reminders.isEmpty()) {
            return;
        }

        Instant currentTime = Instant.now();

        for (AppointmentReminder reminder : reminders) {
            Instant newRemindAt = appointment.getAppointmentAt().minus(reminder.getOffsetMinutes().longValue(),
                    ChronoUnit.MINUTES);

            if (newRemindAt.isAfter(currentTime)) {
                rearmReminder(reminder, newRemindAt);
            } else {
                cancelReminder(reminder, currentTime);
            }
        }

        reminderRepository.saveAllAndFlush(reminders);

    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void cancelPendingReminders(MedicalAppointment appointment) {
        List<AppointmentReminder> pendingReminders = reminderRepository
                .findAllByAppointment_AppointmentIdAndStatusOrderByOffsetMinutesDesc(appointment.getAppointmentId(), AppointmentReminderStatus.PENDING);

        if (pendingReminders.isEmpty()) {
            return;
        }

        Instant cancelledAt = Instant.now();
        pendingReminders.forEach(reminder -> cancelReminder(reminder, cancelledAt));
        reminderRepository.saveAllAndFlush(pendingReminders);
    }

    private void rearmReminder(AppointmentReminder reminder, Instant newRemindAt) {
        reminder.setRemindAt(newRemindAt);
        reminder.setStatus(AppointmentReminderStatus.PENDING);
        reminder.setTriggeredAt(null);
        reminder.setCancelledAt(null);
    }

    private void cancelReminder(AppointmentReminder reminder, Instant cancelledAt) {
        reminder.setStatus(AppointmentReminderStatus.CANCELLED);
        reminder.setTriggeredAt(null);
        reminder.setCancelledAt(cancelledAt);
    }
}
