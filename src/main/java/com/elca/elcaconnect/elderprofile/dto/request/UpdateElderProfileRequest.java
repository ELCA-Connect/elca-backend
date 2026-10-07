package com.elca.elcaconnect.elderprofile.dto.request;

import com.elca.elcaconnect.elderprofile.enums.IndependenceLevel;
import com.elca.elcaconnect.elderprofile.enums.MobilityLevel;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.VERSION_INVALID;
import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.VERSION_REQUIRED;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;

import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.*;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateElderProfileRequest {
    @NotNull(message = VERSION_REQUIRED)
    @PositiveOrZero(message = VERSION_INVALID)
    Long version;

    @Pattern(
            regexp = ".*\\S.*",
            message = FULL_NAME_REQUIRED
    )
    @Size(max = 150, message = FULL_NAME_TOO_LONG)
    String fullName;

    @PastOrPresent(message = DATE_OF_BIRTH_INVALID)
    LocalDate dateOfBirth;

    @Size(max = 50, message = GENDER_TOO_LONG)
    String gender;

    @Pattern(
            regexp = "^$|^\\+?[0-9]{8,15}$",
            message = PHONE_NUMBER_INVALID
    )
    String phoneNumber;

    @Size(max = 1000, message = ADDRESS_TOO_LONG)
    String address;

    @Size(max = 20, message = BLOOD_TYPE_TOO_LONG)
    String bloodType;

    @DecimalMin(
            value = "0.00",
            inclusive = false,
            message = HEIGHT_INVALID
    )
    @DecimalMax(value = "300.00", message = HEIGHT_INVALID)
    @Digits(integer = 3, fraction = 2, message = HEIGHT_INVALID)
    BigDecimal heightCm;

    @DecimalMin(
            value = "0.00",
            inclusive = false,
            message = WEIGHT_INVALID
    )
    @DecimalMax(value = "500.00", message = WEIGHT_INVALID)
    @Digits(integer = 3, fraction = 2, message = WEIGHT_INVALID)
    BigDecimal weightKg;

    @Size(max = 5000, message = MEDICAL_HISTORY_TOO_LONG)
    String medicalHistory;

    @Size(max = 5000, message = CHRONIC_CONDITIONS_TOO_LONG)
    String chronicConditions;

    @Size(max = 5000, message = ALLERGIES_TOO_LONG)
    String allergies;

    MobilityLevel mobilityLevel;

    IndependenceLevel independenceLevel;

    @Size(max = 3000, message = DIETARY_NOTES_TOO_LONG)
    String dietaryNotes;

    @Size(max = 3000, message = SLEEP_NOTES_TOO_LONG)
    String usualSleepNotes;

    @Size(max = 5000, message = CARE_REQUIREMENTS_TOO_LONG)
    String careRequirements;

    @Size(max = 3000, message = BEHAVIOR_NOTES_TOO_LONG)
    String behaviorNotes;

    @Size(max = 150, message = EMERGENCY_CONTACT_NAME_TOO_LONG)
    String emergencyContactName;

    @Pattern(
            regexp = "^$|^\\+?[0-9]{8,15}$",
            message = EMERGENCY_PHONE_INVALID
    )
    String emergencyContactPhone;

    @Size(max = 50, message = EMERGENCY_RELATIONSHIP_TOO_LONG)
    String emergencyContactRelationship;

    public boolean hasChanges() {
        return Stream.of(
                fullName,
                dateOfBirth,
                gender,
                phoneNumber,
                address,
                bloodType,
                heightCm,
                weightKg,
                medicalHistory,
                chronicConditions,
                allergies,
                mobilityLevel,
                independenceLevel,
                dietaryNotes,
                usualSleepNotes,
                careRequirements,
                behaviorNotes,
                emergencyContactName,
                emergencyContactPhone,
                emergencyContactRelationship
        ).anyMatch(value -> value != null);
    }
}
