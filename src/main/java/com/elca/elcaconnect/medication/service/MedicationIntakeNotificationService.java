package com.elca.elcaconnect.medication.service;

import com.elca.elcaconnect.medication.enums.MedicationIntakeReminderOutcome;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MedicationIntakeNotificationService {
    List<UUID> findDueIntakeIds(Instant currentTime, int batchSize);

    MedicationIntakeReminderOutcome processReminder(UUID intakeId);
}
