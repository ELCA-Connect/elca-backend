package com.elca.elcaconnect.aichat.dto.response;

import java.util.List;
import java.util.UUID;

public record AiChatResponse(
        UUID conversationId,
        String answer,
        List<AiMessageAttachmentResponse> mediaFiles,
        boolean duplicate
) {
    public AiChatResponse {
        mediaFiles = mediaFiles == null ? List.of() : List.copyOf(mediaFiles);
    }
}
