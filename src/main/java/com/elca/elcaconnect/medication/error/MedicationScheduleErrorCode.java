package com.elca.elcaconnect.medication.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MedicationScheduleErrorCode implements ErrorCode {
    MEDICATION_SCHEDULE_NOT_FOUND("MEDICATION_SCHEDULE_NOT_FOUND", "Medication schedule was not found.", HttpStatus.NOT_FOUND),

    MEDICATION_SCHEDULE_UPDATE_EMPTY("MEDICATION_SCHEDULE_UPDATE_EMPTY", "At least one field must be provided for update.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_DAYS_REQUIRED("MEDICATION_SCHEDULE_DAYS_REQUIRED", "At least one day of the week is required for a weekly schedule.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_DAYS_NOT_ALLOWED("MEDICATION_SCHEDULE_DAYS_NOT_ALLOWED", "Days of the week must not be provided for a daily schedule.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_DATE_RANGE_INVALID("MEDICATION_SCHEDULE_DATE_RANGE_INVALID", "End date must not be before start date.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_START_DATE_IN_PAST("MEDICATION_SCHEDULE_START_DATE_IN_PAST", "Start date must not be in the past.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_ZONE_ID_INVALID("MEDICATION_SCHEDULE_ZONE_ID_INVALID", "The provided time zone is invalid.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_END_DATE_CONFLICT("MEDICATION_SCHEDULE_END_DATE_CONFLICT", "End date cannot be provided when clearEndDate is true.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_STATUS_CHANGE_NOT_ALLOWED("MEDICATION_SCHEDULE_STATUS_CHANGE_NOT_ALLOWED", "Archived status must be changed through the archive endpoint.", HttpStatus.BAD_REQUEST),

    MEDICATION_SCHEDULE_ARCHIVED("MEDICATION_SCHEDULE_ARCHIVED", "Archived medication schedule cannot be updated.", HttpStatus.CONFLICT),

    MEDICATION_SCHEDULE_NOT_ARCHIVED("MEDICATION_SCHEDULE_NOT_ARCHIVED", "Medication schedule is not archived.", HttpStatus.CONFLICT),

    MEDICATION_NOT_AVAILABLE_FOR_SCHEDULING("MEDICATION_NOT_AVAILABLE_FOR_SCHEDULING", "The medication is not available for scheduling.", HttpStatus.CONFLICT);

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
