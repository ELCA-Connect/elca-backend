package com.elca.elcaconnect.medication.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MedicationValidationCode {
    public static final String MEDICATION_NAME_REQUIRED = "MEDICATION_NAME_REQUIRED";

    public static final String MEDICATION_NAME_TOO_LONG = "MEDICATION_NAME_TOO_LONG";

    public static final String MEDICATION_STRENGTH_INVALID = "MEDICATION_STRENGTH_INVALID";

    public static final String MEDICATION_STRENGTH_UNIT_TOO_LONG = "MEDICATION_STRENGTH_UNIT_TOO_LONG";

    public static final String MEDICATION_FORM_TOO_LONG = "MEDICATION_FORM_TOO_LONG";

    public static final String MEDICATION_PURPOSE_TOO_LONG = "MEDICATION_PURPOSE_TOO_LONG";

    public static final String MEDICATION_INSTRUCTIONS_TOO_LONG = "MEDICATION_INSTRUCTIONS_TOO_LONG";

    public static final String MEDICATION_PRESCRIBED_BY_TOO_LONG = "MEDICATION_PRESCRIBED_BY_TOO_LONG";

    public static final String MEDICATION_NOTES_TOO_LONG = "MEDICATION_NOTES_TOO_LONG";
}
