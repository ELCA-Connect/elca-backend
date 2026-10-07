package com.elca.elcaconnect.elderprofile.error;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ElderValidationCode {
    public static final String FULL_NAME_REQUIRED = "ELDER_FULL_NAME_REQUIRED";

    public static final String FULL_NAME_TOO_LONG = "ELDER_FULL_NAME_TOO_LONG";

    public static final String DATE_OF_BIRTH_INVALID = "ELDER_DATE_OF_BIRTH_INVALID";

    public static final String GENDER_TOO_LONG = "ELDER_GENDER_TOO_LONG";

    public static final String PHONE_NUMBER_INVALID = "ELDER_PHONE_NUMBER_INVALID";

    public static final String ADDRESS_TOO_LONG = "ELDER_ADDRESS_TOO_LONG";

    public static final String BLOOD_TYPE_TOO_LONG = "ELDER_BLOOD_TYPE_TOO_LONG";

    public static final String HEIGHT_INVALID = "ELDER_HEIGHT_INVALID";

    public static final String WEIGHT_INVALID = "ELDER_WEIGHT_INVALID";

    public static final String MEDICAL_HISTORY_TOO_LONG = "ELDER_MEDICAL_HISTORY_TOO_LONG";

    public static final String CHRONIC_CONDITIONS_TOO_LONG = "ELDER_CHRONIC_CONDITIONS_TOO_LONG";

    public static final String ALLERGIES_TOO_LONG = "ELDER_ALLERGIES_TOO_LONG";

    public static final String DIETARY_NOTES_TOO_LONG = "ELDER_DIETARY_NOTES_TOO_LONG";

    public static final String SLEEP_NOTES_TOO_LONG = "ELDER_SLEEP_NOTES_TOO_LONG";

    public static final String CARE_REQUIREMENTS_TOO_LONG = "ELDER_CARE_REQUIREMENTS_TOO_LONG";

    public static final String BEHAVIOR_NOTES_TOO_LONG = "ELDER_BEHAVIOR_NOTES_TOO_LONG";

    public static final String EMERGENCY_CONTACT_NAME_TOO_LONG = "ELDER_EMERGENCY_CONTACT_NAME_TOO_LONG";

    public static final String EMERGENCY_PHONE_INVALID = "ELDER_EMERGENCY_PHONE_INVALID";

    public static final String EMERGENCY_RELATIONSHIP_TOO_LONG = "ELDER_EMERGENCY_RELATIONSHIP_TOO_LONG";

    public static final String RELATIONSHIP_TYPE_TOO_LONG = "ELDER_RELATIONSHIP_TYPE_TOO_LONG";

    public static final String VERSION_REQUIRED = "ELDER_VERSION_REQUIRED";

    public static final String VERSION_INVALID = "ELDER_VERSION_INVALID";

    public static final String MEMBER_EMAIL_REQUIRED = "ELDER_MEMBER_EMAIL_REQUIRED";

    public static final String MEMBER_EMAIL_INVALID = "ELDER_MEMBER_EMAIL_INVALID";

    public static final String MEMBER_EMAIL_TOO_LONG = "ELDER_MEMBER_EMAIL_TOO_LONG";

    public static final String MEMBER_ROLE_REQUIRED = "ELDER_MEMBER_ROLE_REQUIRED";
}
