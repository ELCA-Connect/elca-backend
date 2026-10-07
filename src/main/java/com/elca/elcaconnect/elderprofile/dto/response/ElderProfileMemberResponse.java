package com.elca.elcaconnect.elderprofile.dto.response;

import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;

import java.time.Instant;
import java.util.UUID;

public record ElderProfileMemberResponse(
        UUID id,
        UUID appUserId,
        String email,
        String firstName,
        String lastName,
        String relationshipType,
        ElderMemberRole memberRole,
        ElderMemberStatus status,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}
