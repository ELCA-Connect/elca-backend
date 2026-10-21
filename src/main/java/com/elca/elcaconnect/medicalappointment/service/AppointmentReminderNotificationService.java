package com.elca.elcaconnect.medicalappointment.service;

import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderProcessOutcome;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AppointmentReminderNotificationService {
    AppointmentReminderProcessOutcome processReminder(UUID reminderId);
    List<UUID> findDueReminderIds(Instant currentTime, int batchSize);
}
