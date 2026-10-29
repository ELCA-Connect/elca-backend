package com.elca.elcaconnect.aichat.dto.response;

import java.util.List;

public record AiConversationDetailResponse(
        AiConversationResponse conversation,
        List<AiMessageResponse> messages
) {
    public AiConversationDetailResponse {
        messages = messages == null ? List.of() : List.copyOf(messages);
    }
}
