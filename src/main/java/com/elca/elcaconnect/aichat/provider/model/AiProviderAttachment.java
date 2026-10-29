package com.elca.elcaconnect.aichat.provider.model;

import java.util.UUID;

public record AiProviderAttachment(
        UUID mediaFileId,
        String originalFileName,
        String mimeType,
        Long fileSize,
        String inlineDataUrl
) {
    public static AiProviderAttachment stored(
            UUID mediaFileId,
            String originalFileName,
            String mimeType,
            Long fileSize
    ) {
        return new AiProviderAttachment(mediaFileId, originalFileName, mimeType, fileSize, null);
    }

    public static AiProviderAttachment inline(
            String originalFileName,
            String mimeType,
            Long fileSize,
            String inlineDataUrl
    ) {
        return new AiProviderAttachment(null, originalFileName, mimeType, fileSize, inlineDataUrl);
    }
}
