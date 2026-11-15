package com.elca.elcaconnect.medicalappointment.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum AppointmentReminderErrorCode implements ErrorCode {
    APPOINTMENT_REMINDER_CONFIGURATION_REQUIRED("APPOINTMENT_REMINDER_CONFIGURATION_REQUIRED", "At least one appointment reminder is required.", HttpStatus.BAD_REQUEST),

    APPOINTMENT_REMINDER_TOO_MANY_OFFSETS("APPOINTMENT_REMINDER_TOO_MANY_OFFSETS", "A maximum of 20 appointment reminders is allowed.", HttpStatus.BAD_REQUEST),

    APPOINTMENT_REMINDER_OFFSET_INVALID("APPOINTMENT_REMINDER_OFFSET_INVALID", "Appointment reminder offset must be greater than zero.", HttpStatus.BAD_REQUEST),

    APPOINTMENT_REMINDER_OFFSETS_DUPLICATED("APPOINTMENT_REMINDER_OFFSETS_DUPLICATED", "Appointment reminder offsets must not contain duplicate values.", HttpStatus.BAD_REQUEST),

    APPOINTMENT_REMINDER_TIME_MUST_BE_FUTURE("APPOINTMENT_REMINDER_TIME_MUST_BE_FUTURE", "Appointment reminder time must be in the future.", HttpStatus.BAD_REQUEST),

    APPOINTMENT_REMINDER_MODIFICATION_NOT_ALLOWED("APPOINTMENT_REMINDER_MODIFICATION_NOT_ALLOWED", "Reminders can only be modified for scheduled appointments.", HttpStatus.CONFLICT),

    APPOINTMENT_REMINDER_NO_FUTURE_OFFSETS("APPOINTMENT_REMINDER_NO_FUTURE_OFFSETS", "All appointment reminder times are in the past.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    AppointmentReminderErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String defaultMessage() {
        return defaultMessage;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
