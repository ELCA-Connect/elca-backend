package com.elca.elcaconnect.medication.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MedicationIntakeErrorCode implements ErrorCode {
    MEDICATION_INTAKE_NOT_FOUND("MEDICATION_INTAKE_NOT_FOUND", "Medication intake was not found.", HttpStatus.NOT_FOUND),

    MEDICATION_INTAKE_NOT_RESOLVABLE("MEDICATION_INTAKE_NOT_RESOLVABLE", "Only a pending or missed medication intake can be marked as taken or skipped.", HttpStatus.CONFLICT),

    MEDICATION_INTAKE_TAKEN_AT_INVALID("MEDICATION_INTAKE_TAKEN_AT_INVALID", "The medication taken time is invalid.", HttpStatus.BAD_REQUEST),

    MEDICATION_INTAKE_RANGE_INVALID("MEDICATION_INTAKE_RANGE_INVALID", "The medication intake time range is invalid.", HttpStatus.BAD_REQUEST),

    MEDICATION_INTAKE_RANGE_TOO_LARGE("MEDICATION_INTAKE_RANGE_TOO_LARGE", "The medication intake time range must not exceed 31 days.", HttpStatus.BAD_REQUEST);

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
