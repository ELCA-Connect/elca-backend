package com.elca.elcaconnect.medication.error.validation;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class MedicationScheduleValidationCode {
    public static final String DOSE_AMOUNT_REQUIRED = "MEDICATION_SCHEDULE_DOSE_AMOUNT_REQUIRED";

    public static final String DOSE_AMOUNT_INVALID = "MEDICATION_SCHEDULE_DOSE_AMOUNT_INVALID";

    public static final String DOSE_AMOUNT_PRECISION_INVALID = "MEDICATION_SCHEDULE_DOSE_AMOUNT_PRECISION_INVALID";

    public static final String DOSE_UNIT_REQUIRED = "MEDICATION_SCHEDULE_DOSE_UNIT_REQUIRED";

    public static final String DOSE_UNIT_INVALID = "MEDICATION_SCHEDULE_DOSE_UNIT_INVALID";

    public static final String DOSE_UNIT_TOO_LONG = "MEDICATION_SCHEDULE_DOSE_UNIT_TOO_LONG";

    public static final String SCHEDULED_TIME_REQUIRED = "MEDICATION_SCHEDULE_TIME_REQUIRED";

    public static final String RECURRENCE_TYPE_REQUIRED = "MEDICATION_SCHEDULE_RECURRENCE_TYPE_REQUIRED";

    public static final String DAYS_OF_WEEK_TOO_MANY = "MEDICATION_SCHEDULE_DAYS_OF_WEEK_TOO_MANY";

    public static final String START_DATE_REQUIRED = "MEDICATION_SCHEDULE_START_DATE_REQUIRED";

    public static final String ZONE_ID_INVALID = "MEDICATION_SCHEDULE_ZONE_ID_INVALID";

    public static final String ZONE_ID_TOO_LONG = "MEDICATION_SCHEDULE_ZONE_ID_TOO_LONG";
}
