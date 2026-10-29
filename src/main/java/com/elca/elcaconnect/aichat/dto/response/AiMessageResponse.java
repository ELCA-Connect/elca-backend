package com.elca.elcaconnect.aichat.dto.response;

import com.elca.elcaconnect.aichat.enums.AiMessageRole;
import com.elca.elcaconnect.aichat.enums.AiMessageStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AiMessageResponse(
        UUID messageId,
        AiMessageRole messageRole,
        String content,
        AiMessageStatus status,
        Long sequenceNumber,
        UUID clientMessageId,
        String modelName,
        String errorCode,
        List<AiMessageAttachmentResponse> attachments,
        Instant createdAt,
        Instant updatedAt
) {
}
