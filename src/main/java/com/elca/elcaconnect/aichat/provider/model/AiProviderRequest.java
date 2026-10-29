package com.elca.elcaconnect.aichat.provider.model;

import java.util.List;

public record AiProviderRequest(
        List<AiProviderMessage> messages,
        String promptVersion
) {
    public AiProviderRequest {
        messages = messages == null
                ? List.of()
                : List.copyOf(messages);
    }
}
