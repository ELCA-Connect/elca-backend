package com.elca.elcaconnect.aichat.provider.model;

import java.util.List;

public record AiProviderMessage(
        AiProviderMessageRole role,
        String content,
        List<AiProviderAttachment> attachments
) {
    public AiProviderMessage {
        attachments = attachments == null
                ? List.of()
                : List.copyOf(attachments);
    }

    public static AiProviderMessage system(String content) {
        return new AiProviderMessage(
                AiProviderMessageRole.SYSTEM,
                content,
                List.of()
        );
    }

    public static AiProviderMessage user(String content, List<AiProviderAttachment> attachments) {
        return new AiProviderMessage(
                AiProviderMessageRole.USER,
                content,
                attachments
        );
    }

    public static AiProviderMessage assistant(String content) {
        return new AiProviderMessage(
                AiProviderMessageRole.ASSISTANT,
                content,
                List.of()
        );
    }
}
