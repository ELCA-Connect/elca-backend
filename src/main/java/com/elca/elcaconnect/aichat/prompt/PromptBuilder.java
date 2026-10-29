package com.elca.elcaconnect.aichat.prompt;

import com.elca.elcaconnect.aichat.entity.AiMessage;
import com.elca.elcaconnect.aichat.entity.AiMessageAttachment;
import com.elca.elcaconnect.aichat.enums.AiMessageRole;
import com.elca.elcaconnect.aichat.enums.AiMessageStatus;
import com.elca.elcaconnect.aichat.error.AiChatErrorCode;
import com.elca.elcaconnect.aichat.provider.model.AiProviderAttachment;
import com.elca.elcaconnect.aichat.provider.model.AiProviderMessage;
import com.elca.elcaconnect.aichat.provider.model.AiProviderRequest;
import com.elca.elcaconnect.common.exception.BusinessException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PromptBuilder {
    SystemPrompt systemPrompt;

    public AiProviderRequest buildAuthenticated(
            List<AiMessage> historyMessages,
            AiMessage currentUserMessage,
            List<AiMessageAttachment> currentAttachments
    ) {
        if (currentUserMessage == null || currentUserMessage.getMessageRole() != AiMessageRole.USER) {
            throw new BusinessException(AiChatErrorCode.AI_CURRENT_MESSAGE_INVALID);
        }

        List<AiProviderMessage> messages = baseMessages(historyMessages);
        messages.add(AiProviderMessage.user(
                normalizeContent(currentUserMessage.getContent()),
                mapStoredAttachments(currentAttachments)
        ));

        return new AiProviderRequest(messages, systemPrompt.getVersion());
    }

    public AiProviderRequest buildGuest(String message, List<AiProviderAttachment> attachments) {
        List<AiProviderMessage> messages = baseMessages(List.of());
        messages.add(AiProviderMessage.user(normalizeContent(message), attachments));
        return new AiProviderRequest(messages, systemPrompt.getVersion());
    }

    private List<AiProviderMessage> baseMessages(List<AiMessage> historyMessages) {
        List<AiProviderMessage> messages = new ArrayList<>();
        messages.add(AiProviderMessage.system(systemPrompt.getContent()));

        if (historyMessages == null) {
            return messages;
        }

        historyMessages.stream()
                .filter(this::isUsableHistoryMessage)
                .sorted(Comparator.comparing(AiMessage::getSequenceNumber))
                .map(this::mapHistoryMessage)
                .forEach(messages::add);

        return messages;
    }

    private boolean isUsableHistoryMessage(AiMessage message) {
        return message != null
                && message.getStatus() == AiMessageStatus.COMPLETED
                && message.getContent() != null
                && !message.getContent().isBlank()
                && (message.getMessageRole() == AiMessageRole.USER
                || message.getMessageRole() == AiMessageRole.ASSISTANT);
    }

    private AiProviderMessage mapHistoryMessage(AiMessage message) {
        if (message.getMessageRole() == AiMessageRole.USER) {
            return AiProviderMessage.user(message.getContent().strip(), List.of());
        }
        return AiProviderMessage.assistant(message.getContent().strip());
    }

    private List<AiProviderAttachment> mapStoredAttachments(List<AiMessageAttachment> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return List.of();
        }

        return attachments.stream()
                .sorted(Comparator.comparing(AiMessageAttachment::getDisplayOrder))
                .map(attachment -> AiProviderAttachment.stored(
                        attachment.getMediaFile().getMediaFileId(),
                        attachment.getMediaFile().getOriginalFileName(),
                        attachment.getMediaFile().getMimeType(),
                        attachment.getMediaFile().getFileSize()
                ))
                .toList();
    }

    private String normalizeContent(String content) {
        return content == null ? "" : content.strip();
    }
}
