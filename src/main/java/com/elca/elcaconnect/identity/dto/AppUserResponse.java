package com.elca.elcaconnect.identity.dto;

import com.elca.elcaconnect.identity.entity.AppUserStatus;

import java.time.Instant;
import java.util.UUID;

public record AppUserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        AppUserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
