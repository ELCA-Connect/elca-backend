package com.elca.elcaconnect.medicalappointment.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MedicalAppointmentErrorCode implements ErrorCode {
    MEDICAL_APPOINTMENT_NOT_FOUND("MEDICAL_APPOINTMENT_NOT_FOUND", "Medical appointment was not found.", HttpStatus.NOT_FOUND),

    MEDICAL_APPOINTMENT_TIME_MUST_BE_FUTURE("MEDICAL_APPOINTMENT_TIME_MUST_BE_FUTURE", "Appointment time must be in the future.", HttpStatus.BAD_REQUEST),

    MEDICAL_APPOINTMENT_ZONE_ID_INVALID("MEDICAL_APPOINTMENT_ZONE_ID_INVALID", "Appointment time zone is invalid.", HttpStatus.BAD_REQUEST),

    MEDICAL_APPOINTMENT_UPDATE_EMPTY("MEDICAL_APPOINTMENT_UPDATE_EMPTY", "At least one field must be provided for update.", HttpStatus.BAD_REQUEST),

    MEDICAL_APPOINTMENT_UPDATE_NOT_ALLOWED("MEDICAL_APPOINTMENT_UPDATE_NOT_ALLOWED", "Only a scheduled appointment can be updated.", HttpStatus.CONFLICT),

    MEDICAL_APPOINTMENT_COMPLETION_NOT_ALLOWED("MEDICAL_APPOINTMENT_COMPLETION_NOT_ALLOWED", "Only a scheduled appointment can be completed.", HttpStatus.CONFLICT),

    MEDICAL_APPOINTMENT_CANCELLATION_NOT_ALLOWED("MEDICAL_APPOINTMENT_CANCELLATION_NOT_ALLOWED", "Only a scheduled appointment can be cancelled.",HttpStatus.CONFLICT),

    MEDICAL_APPOINTMENT_DATE_RANGE_INVALID("MEDICAL_APPOINTMENT_DATE_RANGE_INVALID", "The start date must not be after the end date.", HttpStatus.BAD_REQUEST),

    MEDICAL_APPOINTMENT_DURATION_UPDATE_CONFLICT("MEDICAL_APPOINTMENT_DURATION_UPDATE_CONFLICT", "Estimated duration cannot be provided when clearEstimatedDuration is true.", HttpStatus.BAD_REQUEST);

    String code;
    String defaultMessage;
    HttpStatus httpStatus;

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
