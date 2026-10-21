package com.elca.elcaconnect.medication.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MedicationErrorCode implements ErrorCode {

    MEDICATION_NOT_FOUND("MEDICATION_NOT_FOUND", "Medication not found.", HttpStatus.NOT_FOUND),

    MEDICATION_UPDATE_EMPTY("MEDICATION_UPDATE_EMPTY", "No medication fields were provided for update.", HttpStatus.BAD_REQUEST),

    MEDICATION_STRENGTH_UNIT_REQUIRED("MEDICATION_STRENGTH_UNIT_REQUIRED", "Strength unit is required when strength value is provided.", HttpStatus.BAD_REQUEST),

    MEDICATION_STRENGTH_VALUE_REQUIRED("MEDICATION_STRENGTH_VALUE_REQUIRED", "Strength value is required when strength unit is provided.", HttpStatus.BAD_REQUEST),

    MEDICATION_STATUS_CHANGE_NOT_ALLOWED("MEDICATION_STATUS_CHANGE_NOT_ALLOWED", "Archived status cannot be assigned through create or update.", HttpStatus.BAD_REQUEST),

    MEDICATION_ARCHIVED("MEDICATION_ARCHIVED", "Archived medication cannot be modified.", HttpStatus.CONFLICT),

    MEDICATION_NOT_ARCHIVED("MEDICATION_NOT_ARCHIVED", "Medication is not archived.", HttpStatus.CONFLICT);

    String code;
    String defaultMessage;
    HttpStatus httpStatus;

    MedicationErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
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
