package com.elca.elcaconnect.elderprofile.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.Optional;

public enum ElderErrorCode implements ErrorCode {
    ELDER_PROFILE_NOT_FOUND("ELDER_PROFILE_NOT_FOUND",
            "Elder profile was not found.", HttpStatus.NOT_FOUND),

    ELDER_PROFILE_ARCHIVED("ELDER_PROFILE_ARCHIVED",
            "Archived elder profile cannot be modified.", HttpStatus.CONFLICT),

    ELDER_PROFILE_ACCESS_DENIED("ELDER_PROFILE_ACCESS_DENIED",
            "You do not have permission to access this elder profile.", HttpStatus.FORBIDDEN),

    ELDER_PROFILE_EDIT_FORBIDDEN("ELDER_PROFILE_EDIT_FORBIDDEN",
            "You do not have permission to edit this elder profile.", HttpStatus.FORBIDDEN),

    ELDER_PROFILE_OWNER_REQUIRED("ELDER_PROFILE_OWNER_REQUIRED",
            "Only the profile owner can perform this action.", HttpStatus.FORBIDDEN),

    ELDER_MEMBER_NOT_FOUND("ELDER_MEMBER_NOT_FOUND",
            "Elder profile member was not found.", HttpStatus.NOT_FOUND),

    ELDER_MEMBER_ALREADY_EXISTS("ELDER_MEMBER_ALREADY_EXISTS",
            "This user is already a member of the elder profile.", HttpStatus.CONFLICT),

    ELDER_MEMBER_INACTIVE("ELDER_MEMBER_INACTIVE",
            "This elder profile membership is not active.", HttpStatus.CONFLICT),

    ELDER_MEMBER_USER_NOT_FOUND("ELDER_MEMBER_USER_NOT_FOUND",
            "The user being added was not found.", HttpStatus.NOT_FOUND),

    ELDER_OWNER_ROLE_NOT_ASSIGNABLE("ELDER_OWNER_ROLE_NOT_ASSIGNABLE",
            "The owner role cannot be assigned through member management.", HttpStatus.CONFLICT),

    ELDER_OWNER_ACCESS_IMMUTABLE("ELDER_OWNER_ACCESS_IMMUTABLE",
            "Owner access cannot be changed.", HttpStatus.CONFLICT),

    ELDER_OWNER_CANNOT_BE_REVOKED("ELDER_OWNER_CANNOT_BE_REVOKED",
            "The owner cannot be removed from the elder profile.", HttpStatus.CONFLICT),

    ELDER_FULL_NAME_REQUIRED(ElderValidationCode.FULL_NAME_REQUIRED,
        "Full name is required.", HttpStatus.BAD_REQUEST),

    ELDER_FULL_NAME_TOO_LONG(ElderValidationCode.FULL_NAME_TOO_LONG,
        "Full name must not exceed 150 characters.", HttpStatus.BAD_REQUEST),

    ELDER_DATE_OF_BIRTH_INVALID(ElderValidationCode.DATE_OF_BIRTH_INVALID,
        "Date of birth must not be in the future.", HttpStatus.BAD_REQUEST),

    ELDER_GENDER_TOO_LONG(ElderValidationCode.GENDER_TOO_LONG,
        "Gender must not exceed 50 characters.", HttpStatus.BAD_REQUEST),

    ELDER_PHONE_NUMBER_INVALID(ElderValidationCode.PHONE_NUMBER_INVALID,
        "Phone number must contain between 8 and 15 digits.", HttpStatus.BAD_REQUEST),

    ELDER_ADDRESS_TOO_LONG(ElderValidationCode.ADDRESS_TOO_LONG,
        "Address must not exceed 1000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_BLOOD_TYPE_TOO_LONG(ElderValidationCode.BLOOD_TYPE_TOO_LONG,
        "Blood type must not exceed 20 characters.", HttpStatus.BAD_REQUEST),

    ELDER_HEIGHT_INVALID(ElderValidationCode.HEIGHT_INVALID,
        "Height must be greater than 0 and not exceed 300 centimeters.", HttpStatus.BAD_REQUEST),

    ELDER_WEIGHT_INVALID(ElderValidationCode.WEIGHT_INVALID,
        "Weight must be greater than 0 and not exceed 500 kilograms.", HttpStatus.BAD_REQUEST),

    ELDER_MEDICAL_HISTORY_TOO_LONG(ElderValidationCode.MEDICAL_HISTORY_TOO_LONG,
        "Medical history must not exceed 5000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_CHRONIC_CONDITIONS_TOO_LONG(ElderValidationCode.CHRONIC_CONDITIONS_TOO_LONG,
        "Chronic conditions must not exceed 5000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_ALLERGIES_TOO_LONG(ElderValidationCode.ALLERGIES_TOO_LONG,
        "Allergies must not exceed 5000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_DIETARY_NOTES_TOO_LONG(ElderValidationCode.DIETARY_NOTES_TOO_LONG,
        "Dietary notes must not exceed 3000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_SLEEP_NOTES_TOO_LONG(ElderValidationCode.SLEEP_NOTES_TOO_LONG,
        "Sleep notes must not exceed 3000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_CARE_REQUIREMENTS_TOO_LONG(ElderValidationCode.CARE_REQUIREMENTS_TOO_LONG,
            "Care requirements must not exceed 5000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_BEHAVIOR_NOTES_TOO_LONG(ElderValidationCode.BEHAVIOR_NOTES_TOO_LONG,
        "Behavior notes must not exceed 3000 characters.", HttpStatus.BAD_REQUEST),

    ELDER_EMERGENCY_CONTACT_NAME_TOO_LONG(ElderValidationCode.EMERGENCY_CONTACT_NAME_TOO_LONG,
        "Emergency contact name must not exceed 150 characters.", HttpStatus.BAD_REQUEST),

    ELDER_EMERGENCY_PHONE_INVALID(ElderValidationCode.EMERGENCY_PHONE_INVALID,
        "Emergency phone number must contain between 8 and 15 digits.", HttpStatus.BAD_REQUEST),

    ELDER_EMERGENCY_RELATIONSHIP_TOO_LONG(ElderValidationCode.EMERGENCY_RELATIONSHIP_TOO_LONG,
        "Emergency contact relationship must not exceed 50 characters.", HttpStatus.BAD_REQUEST),

    ELDER_RELATIONSHIP_TYPE_TOO_LONG(ElderValidationCode.RELATIONSHIP_TYPE_TOO_LONG,
            "Relationship type must not exceed 50 characters.", HttpStatus.BAD_REQUEST),

    ELDER_VERSION_REQUIRED(ElderValidationCode.VERSION_REQUIRED,
        "Resource version is required.", HttpStatus.BAD_REQUEST),

    ELDER_VERSION_INVALID(ElderValidationCode.VERSION_INVALID,
        "Resource version must not be negative.", HttpStatus.BAD_REQUEST),

    ELDER_MEMBER_EMAIL_REQUIRED(ElderValidationCode.MEMBER_EMAIL_REQUIRED,
        "Member email is required.", HttpStatus.BAD_REQUEST),

    ELDER_MEMBER_EMAIL_INVALID(ElderValidationCode.MEMBER_EMAIL_INVALID,
        "Member email format is invalid.", HttpStatus.BAD_REQUEST),

    ELDER_MEMBER_EMAIL_TOO_LONG(ElderValidationCode.MEMBER_EMAIL_TOO_LONG,
        "Member email must not exceed 320 characters.", HttpStatus.BAD_REQUEST),

    ELDER_MEMBER_ROLE_REQUIRED(ElderValidationCode.MEMBER_ROLE_REQUIRED,
        "Member role is required.", HttpStatus.BAD_REQUEST),

    ELDER_PROFILE_VERSION_CONFLICT("ELDER_PROFILE_VERSION_CONFLICT",
                "The elder profile was modified by another user. Please reload and try again.", HttpStatus.CONFLICT
        ),

    ELDER_PROFILE_NO_CHANGES("ELDER_PROFILE_NO_CHANGES",
            "At least one profile field must be provided for update.", HttpStatus.BAD_REQUEST
    ),

    ELDER_MEMBER_VERSION_CONFLICT("ELDER_MEMBER_VERSION_CONFLICT",
            "The member information was modified by another user. Please reload and try again.", HttpStatus.CONFLICT
    ),

    ELDER_MEMBER_USER_UNAVAILABLE("ELDER_MEMBER_USER_UNAVAILABLE",
            "The selected user is not available for profile sharing.", HttpStatus.CONFLICT
    );

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    ElderErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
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

    public static Optional<ElderErrorCode> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }

        return Arrays.stream(values())
                .filter(errorCode -> errorCode.code().equals(code))
                .findFirst();
    }
}
