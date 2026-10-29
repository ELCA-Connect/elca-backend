package com.elca.elcaconnect.aichat.provider.model;

public record AiProviderResponse(
        String content,
        String modelName,
        Integer inputTokens,
        Integer outputTokens
) {
}
