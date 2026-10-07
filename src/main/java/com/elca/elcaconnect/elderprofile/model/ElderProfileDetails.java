package com.elca.elcaconnect.elderprofile.model;

import com.elca.elcaconnect.elderprofile.enums.IndependenceLevel;
import com.elca.elcaconnect.elderprofile.enums.MobilityLevel;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ElderProfileDetails(
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String phoneNumber,
        String address,
        String bloodType,
        BigDecimal heightCm,
        BigDecimal weightKg,
        String medicalHistory,
        String chronicConditions,
        String allergies,
        MobilityLevel mobilityLevel,
        IndependenceLevel independenceLevel,
        String dietaryNotes,
        String usualSleepNotes,
        String careRequirements,
        String behaviorNotes,
        String emergencyContactName,
        String emergencyContactPhone,
        String emergencyContactRelationship
) {
}
