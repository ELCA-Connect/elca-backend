package com.elca.elcaconnect.aichat.dto.response;

import com.elca.elcaconnect.aichat.enums.AiConversationStatus;

import java.time.Instant;
import java.util.UUID;

public record AiConversationResponse(
        UUID conversationId,
        String title,
        AiConversationStatus status,
        Instant lastMessageAt,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}
