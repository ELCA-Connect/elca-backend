package com.elca.elcaconnect.aichat.dto.response;

import com.elca.elcaconnect.media.enums.MediaFileType;

import java.util.UUID;

public record AiMessageAttachmentResponse(
        UUID attachmentId,
        UUID mediaFileId,
        String originalFileName,
        String mimeType,
        String fileExtension,
        Long fileSize,
        MediaFileType fileType,
        Integer displayOrder,
        String readUrl
) {
}
