package com.elca.elcaconnect.elderprofile.dto.response;

import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import com.elca.elcaconnect.elderprofile.enums.ElderProfileStatus;
import com.elca.elcaconnect.elderprofile.enums.IndependenceLevel;
import com.elca.elcaconnect.elderprofile.enums.MobilityLevel;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ElderProfileResponse(
        UUID id,
        UUID createdByUserId,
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
        String emergencyContactRelationship,
        ElderProfileStatus status,
        ElderMemberRole currentUserRole,
        UUID avatarMediaFileId,
        String avatarUrl,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}
