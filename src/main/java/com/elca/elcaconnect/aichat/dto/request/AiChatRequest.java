package com.elca.elcaconnect.aichat.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.CLIENT_MESSAGE_ID_REQUIRED;
import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.MESSAGE_CONTENT_TOO_LONG;

public record AiChatRequest(
        UUID conversationId,

        @NotNull(message = CLIENT_MESSAGE_ID_REQUIRED)
        UUID clientMessageId,

        @Size(max = 4_000, message = MESSAGE_CONTENT_TOO_LONG)
        String message
) {
}
