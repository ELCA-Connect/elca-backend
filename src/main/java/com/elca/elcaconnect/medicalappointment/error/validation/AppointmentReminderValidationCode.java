package com.elca.elcaconnect.medicalappointment.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AppointmentReminderValidationCode {
    public static final String OFFSETS_REQUIRED = "APPOINTMENT_REMINDER_OFFSETS_REQUIRED";

    public static final String TOO_MANY_OFFSETS = "APPOINTMENT_REMINDER_TOO_MANY_OFFSETS";

    public static final String OFFSET_REQUIRED = "APPOINTMENT_REMINDER_OFFSET_REQUIRED";

    public static final String OFFSET_INVALID = "APPOINTMENT_REMINDER_OFFSET_INVALID";

    public static final String OFFSETS_DUPLICATED = "APPOINTMENT_REMINDER_OFFSETS_DUPLICATED";
}
