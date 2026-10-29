package com.elca.elcaconnect.aichat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.aichat.error.validation.AiValidationCode.*;

public record AiConversationRenameRequest(
        @NotBlank(message = CONVERSATION_TITLE_REQUIRED)
        @Size(max = 200, message = CONVERSATION_TITLE_TOO_LONG)
        String title,

        @NotNull(message = VERSION_REQUIRED)
        @PositiveOrZero(message = VERSION_INVALID)
        Long version
) {
}
