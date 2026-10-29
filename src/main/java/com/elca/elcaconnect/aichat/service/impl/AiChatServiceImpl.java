package com.elca.elcaconnect.aichat.service.impl;

import com.elca.elcaconnect.aichat.config.AiChatProperties;
import com.elca.elcaconnect.aichat.dto.request.AiChatRequest;
import com.elca.elcaconnect.aichat.dto.request.AiConversationRenameRequest;
import com.elca.elcaconnect.aichat.dto.response.AiChatResponse;
import com.elca.elcaconnect.aichat.dto.response.AiConversationDetailResponse;
import com.elca.elcaconnect.aichat.dto.response.AiConversationResponse;
import com.elca.elcaconnect.aichat.dto.response.AiMessageAttachmentResponse;
import com.elca.elcaconnect.aichat.dto.response.AiMessageResponse;
import com.elca.elcaconnect.aichat.entity.AiConversation;
import com.elca.elcaconnect.aichat.entity.AiMessage;
import com.elca.elcaconnect.aichat.entity.AiMessageAttachment;
import com.elca.elcaconnect.aichat.enums.AiConversationStatus;
import com.elca.elcaconnect.aichat.enums.AiMessageRole;
import com.elca.elcaconnect.aichat.enums.AiMessageStatus;
import com.elca.elcaconnect.aichat.error.AiChatErrorCode;
import com.elca.elcaconnect.aichat.mapper.AiChatMapper;
import com.elca.elcaconnect.aichat.prompt.PromptBuilder;
import com.elca.elcaconnect.aichat.provider.AiProviderException;
import com.elca.elcaconnect.aichat.provider.model.AiProviderAttachment;
import com.elca.elcaconnect.aichat.provider.model.AiProviderClient;
import com.elca.elcaconnect.aichat.provider.model.AiProviderRequest;
import com.elca.elcaconnect.aichat.provider.model.AiProviderResponse;
import com.elca.elcaconnect.aichat.repository.AiConversationRepository;
import com.elca.elcaconnect.aichat.repository.AiMessageAttachmentRepository;
import com.elca.elcaconnect.aichat.repository.AiMessageRepository;
import com.elca.elcaconnect.aichat.service.AiChatService;
import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.media.entity.MediaFile;
import com.elca.elcaconnect.media.service.MediaFileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.ai.provider", name = "enabled", havingValue = "true")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiChatServiceImpl implements AiChatService {
    static final int MAX_IMAGES = 3;
    static final long MAX_TOTAL_IMAGE_BYTES = 20L * 1024L * 1024L;
    static final int TITLE_MAX_LENGTH = 60;
    static final String DEFAULT_TITLE = "Image conversation";

    AiConversationRepository conversationRepository;
    AiMessageRepository messageRepository;
    AiMessageAttachmentRepository attachmentRepository;
    CurrentAppUserProvider currentAppUserProvider;
    MediaFileService mediaFileService;
    AiChatMapper aiChatMapper;
    PromptBuilder promptBuilder;
    AiProviderClient aiProviderClient;
    AiChatProperties aiChatProperties;
    TransactionTemplate transactionTemplate;

    @Override
    public AiChatResponse chat(AiChatRequest request, List<MultipartFile> images) {
        List<MultipartFile> normalizedImages = normalizeImages(images);
        String normalizedMessage = stripToNull(request.message());
        validateMessage(normalizedMessage, normalizedImages);

        AppUser currentUser = findCurrentUserOrNull();

        if (currentUser == null) {
            return guestChat(request, normalizedMessage, normalizedImages);
        }

        return authenticatedChat(request, normalizedMessage, normalizedImages, currentUser);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiConversationResponse> getMyConversations(Pageable pageable) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        return conversationRepository
                .findAllByAppUser_IdAndStatusOrderByLastMessageAtDescCreatedAtDesc(
                        currentUser.getId(),
                        AiConversationStatus.ACTIVE,
                        pageable
                )
                .map(aiChatMapper::toConversationResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AiConversationDetailResponse getConversation(UUID conversationId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        AiConversation conversation = requireOwnedConversation(conversationId, currentUser.getId());
        requireActive(conversation);

        List<AiMessage> messages = messageRepository
                .findAllByConversation_ConversationIdOrderBySequenceNumberAsc(conversationId);

        Map<UUID, List<AiMessageAttachment>> attachmentsByMessage = loadAttachmentsByMessage(messages);

        List<AiMessageResponse> messageResponses = messages.stream()
                .map(message -> mapMessageResponse(
                        message,
                        attachmentsByMessage.getOrDefault(message.getMessageId(), List.of())
                ))
                .toList();

        return new AiConversationDetailResponse(
                aiChatMapper.toConversationResponse(conversation),
                messageResponses
        );
    }

    @Override
    @Transactional
    public AiConversationResponse renameConversation(UUID conversationId, AiConversationRenameRequest request) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        AiConversation conversation = requireLockedOwnedConversation(conversationId, currentUser.getId());
        requireActive(conversation);
        validateVersion(request.version(), conversation.getVersion());

        String normalizedTitle = request.title().strip();

        if (Objects.equals(conversation.getTitle(), normalizedTitle)) {
            throw new BusinessException(AiChatErrorCode.AI_CONVERSATION_TITLE_UNCHANGED);
        }

        conversation.setTitle(normalizedTitle);
        return aiChatMapper.toConversationResponse(saveConversation(conversation));
    }

    @Override
    @Transactional
    public void archiveConversation(UUID conversationId, Long version) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        AiConversation conversation = requireLockedOwnedConversation(conversationId, currentUser.getId());

        if (conversation.getStatus() == AiConversationStatus.ARCHIVED) {
            return;
        }

        validateVersion(version, conversation.getVersion());
        conversation.setStatus(AiConversationStatus.ARCHIVED);
        saveConversation(conversation);
    }

    private AiChatResponse guestChat(
            AiChatRequest request,
            String message,
            List<MultipartFile> images
    ) {
        if (request.conversationId() != null) {
            throw new BusinessException(AiChatErrorCode.AI_GUEST_CONVERSATION_NOT_ALLOWED);
        }

        List<AiProviderAttachment> inlineImages = buildInlineImages(images);
        AiProviderRequest providerRequest = promptBuilder.buildGuest(message, inlineImages);
        AiProviderResponse providerResponse = callProvider(providerRequest);

        return new AiChatResponse(
                null,
                cleanAnswer(providerResponse.content()),
                List.of(),
                false
        );
    }

    private AiChatResponse authenticatedChat(
            AiChatRequest request,
            String message,
            List<MultipartFile> images,
            AppUser currentUser
    ) {
        AuthenticatedExchange exchange = transactionTemplate.execute(status ->
                startAuthenticatedExchange(request, message, images, currentUser)
        );

        if (exchange == null) {
            throw new BusinessException(AiChatErrorCode.AI_CHAT_PROCESSING_FAILED);
        }

        if (exchange.completedResponse() != null) {
            return exchange.completedResponse();
        }

        try {
            AiProviderResponse providerResponse = callProvider(exchange.providerRequest());
            String answer = cleanAnswer(providerResponse.content());

            AiChatResponse response = transactionTemplate.execute(status -> completeExchange(
                    exchange,
                    providerResponse,
                    answer
            ));

            if (response == null) {
                throw new BusinessException(AiChatErrorCode.AI_CHAT_PROCESSING_FAILED);
            }

            return response;

        } catch (RuntimeException exception) {
            markAssistantFailedSafely(exchange.assistantMessageId(), resolveErrorCode(exception));
            throw exception;
        }
    }

    private AuthenticatedExchange startAuthenticatedExchange(
            AiChatRequest request,
            String message,
            List<MultipartFile> images,
            AppUser currentUser
    ) {
        AiConversation conversation = getOrCreateConversation(request.conversationId(), message, currentUser);

        AiMessage existingUserMessage = messageRepository
                .findByConversation_ConversationIdAndClientMessageId(
                        conversation.getConversationId(),
                        request.clientMessageId()
                )
                .orElse(null);

        if (existingUserMessage != null) {
            return resolveExistingExchange(conversation, existingUserMessage, message, images.size());
        }

        long latestSequence = messageRepository
                .findTopByConversation_ConversationIdOrderBySequenceNumberDesc(conversation.getConversationId())
                .map(AiMessage::getSequenceNumber)
                .orElse(0L);

        AiMessage userMessage = new AiMessage();
        userMessage.setConversation(conversation);
        userMessage.setMessageRole(AiMessageRole.USER);
        userMessage.setContent(message);
        userMessage.setStatus(AiMessageStatus.COMPLETED);
        userMessage.setSequenceNumber(latestSequence + 1);
        userMessage.setClientMessageId(request.clientMessageId());
        messageRepository.saveAndFlush(userMessage);

        List<AiMessageAttachment> attachments = saveAttachments(conversation, userMessage, images);

        AiMessage assistantMessage = new AiMessage();
        assistantMessage.setConversation(conversation);
        assistantMessage.setMessageRole(AiMessageRole.ASSISTANT);
        assistantMessage.setStatus(AiMessageStatus.PROCESSING);
        assistantMessage.setSequenceNumber(latestSequence + 2);
        messageRepository.saveAndFlush(assistantMessage);

        conversation.setLastMessageAt(Instant.now());
        conversationRepository.saveAndFlush(conversation);

        AiProviderRequest providerRequest = buildAuthenticatedPrompt(
                conversation.getConversationId(),
                userMessage,
                attachments
        );

        return AuthenticatedExchange.pending(
                conversation.getConversationId(),
                userMessage.getMessageId(),
                assistantMessage.getMessageId(),
                providerRequest,
                false
        );
    }

    private AuthenticatedExchange resolveExistingExchange(
            AiConversation conversation,
            AiMessage userMessage,
            String message,
            int imageCount
    ) {
        if (userMessage.getMessageRole() != AiMessageRole.USER
                || !Objects.equals(userMessage.getContent(), message)
                || attachmentRepository.countByMessage_MessageId(userMessage.getMessageId()) != imageCount) {
            throw new BusinessException(AiChatErrorCode.AI_CLIENT_MESSAGE_ID_CONFLICT);
        }

        AiMessage assistantMessage = messageRepository
                .findByConversation_ConversationIdAndSequenceNumberAndMessageRole(
                        conversation.getConversationId(),
                        userMessage.getSequenceNumber() + 1,
                        AiMessageRole.ASSISTANT
                )
                .orElseThrow(() -> new BusinessException(AiChatErrorCode.AI_ASSISTANT_MESSAGE_NOT_FOUND));

        if (assistantMessage.getStatus() == AiMessageStatus.COMPLETED) {
            List<AiMessageAttachment> attachments = attachmentRepository
                    .findAllByMessage_MessageIdOrderByDisplayOrderAsc(userMessage.getMessageId());

            return AuthenticatedExchange.completed(new AiChatResponse(
                    conversation.getConversationId(),
                    assistantMessage.getContent(),
                    mapAttachmentResponses(attachments),
                    true
            ));
        }

        if (assistantMessage.getStatus() == AiMessageStatus.PROCESSING) {
            throw new BusinessException(AiChatErrorCode.AI_MESSAGE_PROCESSING_CONFLICT);
        }

        assistantMessage.setStatus(AiMessageStatus.PROCESSING);
        assistantMessage.setErrorCode(null);
        messageRepository.saveAndFlush(assistantMessage);

        List<AiMessageAttachment> attachments = attachmentRepository
                .findAllByMessage_MessageIdOrderByDisplayOrderAsc(userMessage.getMessageId());

        AiProviderRequest providerRequest = buildAuthenticatedPrompt(
                conversation.getConversationId(),
                userMessage,
                attachments
        );

        return AuthenticatedExchange.pending(
                conversation.getConversationId(),
                userMessage.getMessageId(),
                assistantMessage.getMessageId(),
                providerRequest,
                true
        );
    }

    private AiChatResponse completeExchange(
            AuthenticatedExchange exchange,
            AiProviderResponse providerResponse,
            String answer
    ) {
        AiMessage assistantMessage = messageRepository
                .findByMessageId(exchange.assistantMessageId())
                .orElseThrow(() -> new BusinessException(AiChatErrorCode.AI_ASSISTANT_MESSAGE_NOT_FOUND));

        if (assistantMessage.getStatus() != AiMessageStatus.PROCESSING) {
            throw new BusinessException(AiChatErrorCode.AI_MESSAGE_STATE_CONFLICT);
        }

        assistantMessage.setContent(answer);
        assistantMessage.setStatus(AiMessageStatus.COMPLETED);
        assistantMessage.setModelName(stripToNull(providerResponse.modelName()));
        assistantMessage.setPromptVersion(exchange.providerRequest().promptVersion());
        assistantMessage.setInputTokens(normalizeTokenCount(providerResponse.inputTokens()));
        assistantMessage.setOutputTokens(normalizeTokenCount(providerResponse.outputTokens()));
        assistantMessage.setErrorCode(null);
        messageRepository.saveAndFlush(assistantMessage);

        AiConversation conversation = assistantMessage.getConversation();
        conversation.setLastMessageAt(Instant.now());
        conversationRepository.saveAndFlush(conversation);

        List<AiMessageAttachment> attachments = attachmentRepository
                .findAllByMessage_MessageIdOrderByDisplayOrderAsc(exchange.userMessageId());

        return new AiChatResponse(
                exchange.conversationId(),
                answer,
                mapAttachmentResponses(attachments),
                exchange.retry()
        );
    }

    private AiProviderRequest buildAuthenticatedPrompt(
            UUID conversationId,
            AiMessage currentUserMessage,
            List<AiMessageAttachment> currentAttachments
    ) {
        PageRequest limit = PageRequest.of(0, aiChatProperties.getMaxHistoryMessages());

        List<AiMessage> history = messageRepository
                .findAllByConversation_ConversationIdAndStatusAndSequenceNumberLessThanOrderBySequenceNumberDesc(
                        conversationId,
                        AiMessageStatus.COMPLETED,
                        currentUserMessage.getSequenceNumber(),
                        limit
                );

        return promptBuilder.buildAuthenticated(history, currentUserMessage, currentAttachments);
    }

    private List<AiMessageAttachment> saveAttachments(
            AiConversation conversation,
            AiMessage userMessage,
            List<MultipartFile> images
    ) {
        if (images.isEmpty()) {
            return List.of();
        }

        List<AiMessageAttachment> attachments = new ArrayList<>();

        for (int index = 0; index < images.size(); index++) {
            MediaFile mediaFile = mediaFileService.uploadAiChatAttachment(
                    conversation.getConversationId(),
                    images.get(index)
            );

            AiMessageAttachment attachment = new AiMessageAttachment();
            attachment.setMessage(userMessage);
            attachment.setMediaFile(mediaFile);
            attachment.setDisplayOrder(index);
            attachments.add(attachment);
        }

        return attachmentRepository.saveAllAndFlush(attachments);
    }

    private List<AiProviderAttachment> buildInlineImages(List<MultipartFile> images) {
        if (images.isEmpty()) {
            return List.of();
        }

        long totalSize = images.stream().mapToLong(MultipartFile::getSize).sum();

        if (totalSize > MAX_TOTAL_IMAGE_BYTES) {
            throw new BusinessException(AiChatErrorCode.AI_ATTACHMENT_SIZE_EXCEEDED);
        }

        return images.stream().map(this::toInlineImage).toList();
    }

    private AiProviderAttachment toInlineImage(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            String mimeType = detectImageMimeType(bytes);

            if (mimeType == null) {
                throw new BusinessException(AiChatErrorCode.AI_ATTACHMENT_TYPE_NOT_SUPPORTED);
            }

            String dataUrl = "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(bytes);

            return AiProviderAttachment.inline(
                    file.getOriginalFilename(),
                    mimeType,
                    file.getSize(),
                    dataUrl
            );

        } catch (IOException exception) {
            throw new BusinessException(AiChatErrorCode.AI_ATTACHMENT_READ_FAILED);
        }
    }

    private AiProviderResponse callProvider(AiProviderRequest request) {
        try {
            return aiProviderClient.generate(request);
        } catch (AiProviderException exception) {
            throw new BusinessException(exception.getErrorCode());
        }
    }

    private AppUser findCurrentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken) || !authentication.isAuthenticated()) {
            return null;
        }

        return currentAppUserProvider.requireCurrentAppUser();
    }

    private AiConversation getOrCreateConversation(UUID conversationId, String message, AppUser currentUser) {
        if (conversationId == null) {
            AiConversation conversation = new AiConversation();
            conversation.setAppUser(currentUser);
            conversation.setTitle(buildTitle(message));
            conversation.setStatus(AiConversationStatus.ACTIVE);
            conversation.setLastMessageAt(Instant.now());
            return conversationRepository.saveAndFlush(conversation);
        }

        AiConversation conversation = requireLockedOwnedConversation(conversationId, currentUser.getId());
        requireActive(conversation);
        return conversation;
    }

    private AiConversation requireOwnedConversation(UUID conversationId, UUID appUserId) {
        return conversationRepository.findByConversationIdAndAppUser_Id(conversationId, appUserId)
                .orElseThrow(() -> new BusinessException(AiChatErrorCode.AI_CONVERSATION_NOT_FOUND));
    }

    private AiConversation requireLockedOwnedConversation(UUID conversationId, UUID appUserId) {
        return conversationRepository.findLockedByConversationIdAndAppUser_Id(conversationId, appUserId)
                .orElseThrow(() -> new BusinessException(AiChatErrorCode.AI_CONVERSATION_NOT_FOUND));
    }

    private void requireActive(AiConversation conversation) {
        if (conversation.getStatus() != AiConversationStatus.ACTIVE) {
            throw new BusinessException(AiChatErrorCode.AI_CONVERSATION_ARCHIVED);
        }
    }

    private Map<UUID, List<AiMessageAttachment>> loadAttachmentsByMessage(List<AiMessage> messages) {
        if (messages.isEmpty()) {
            return Map.of();
        }

        List<UUID> messageIds = messages.stream().map(AiMessage::getMessageId).toList();

        return attachmentRepository
                .findAllByMessage_MessageIdInOrderByMessage_MessageIdAscDisplayOrderAsc(messageIds)
                .stream()
                .collect(Collectors.groupingBy(
                        attachment -> attachment.getMessage().getMessageId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    private AiMessageResponse mapMessageResponse(
            AiMessage message,
            List<AiMessageAttachment> attachments
    ) {
        return aiChatMapper.toMessageResponse(message, mapAttachmentResponses(attachments));
    }

    private List<AiMessageAttachmentResponse> mapAttachmentResponses(List<AiMessageAttachment> attachments) {
        return attachments.stream()
                .sorted(Comparator.comparing(AiMessageAttachment::getDisplayOrder))
                .map(attachment -> aiChatMapper.toAttachmentResponse(
                        attachment,
                        mediaFileService.createReadUrl(attachment.getMediaFile().getMediaFileId())
                ))
                .toList();
    }

    private void markAssistantFailedSafely(UUID assistantMessageId, String errorCode) {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                AiMessage assistantMessage = messageRepository
                        .findByMessageId(assistantMessageId)
                        .orElse(null);

                if (assistantMessage == null || assistantMessage.getStatus() != AiMessageStatus.PROCESSING) {
                    return;
                }

                assistantMessage.setStatus(AiMessageStatus.FAILED);
                assistantMessage.setContent(null);
                assistantMessage.setErrorCode(errorCode);
                messageRepository.saveAndFlush(assistantMessage);
            });
        } catch (RuntimeException failureException) {
            log.error("Could not mark assistant message as failed. assistantMessageId={}",
                    assistantMessageId,
                    failureException);
        }
    }

    private String resolveErrorCode(RuntimeException exception) {
        if (exception instanceof BusinessException) {
            return AiChatErrorCode.AI_CHAT_PROCESSING_FAILED.code();
        }
        return AiChatErrorCode.AI_PROVIDER_UNAVAILABLE.code();
    }

    private void validateMessage(String message, List<MultipartFile> images) {
        if (message == null && images.isEmpty()) {
            throw new BusinessException(AiChatErrorCode.AI_MESSAGE_EMPTY);
        }

        if (images.size() > MAX_IMAGES) {
            throw new BusinessException(AiChatErrorCode.AI_ATTACHMENT_LIMIT_EXCEEDED);
        }

        long totalSize = images.stream().mapToLong(MultipartFile::getSize).sum();
        if (totalSize > MAX_TOTAL_IMAGE_BYTES) {
            throw new BusinessException(AiChatErrorCode.AI_ATTACHMENT_SIZE_EXCEEDED);
        }
    }

    private List<MultipartFile> normalizeImages(List<MultipartFile> images) {
        if (images == null) {
            return List.of();
        }

        return images.stream()
                .filter(Objects::nonNull)
                .filter(image -> !image.isEmpty())
                .toList();
    }

    private String buildTitle(String message) {
        if (message == null) {
            return DEFAULT_TITLE;
        }

        return message.length() <= TITLE_MAX_LENGTH
                ? message
                : message.substring(0, TITLE_MAX_LENGTH);
    }

    private String cleanAnswer(String content) {
        if (content == null || content.isBlank()) {
            throw new BusinessException(AiChatErrorCode.AI_RESPONSE_EMPTY);
        }

        String cleaned = content
                .replaceAll("(?is)<think\\b[^>]*>.*?</think>", "")
                .replaceAll("(?is)<think\\b[^>]*>.*$", "")
                .replaceAll("(?i)</?think\\b[^>]*>", "")
                .strip();

        if (cleaned.isBlank()) {
            throw new BusinessException(AiChatErrorCode.AI_RESPONSE_EMPTY);
        }

        return cleaned;
    }

    private String detectImageMimeType(byte[] data) {
        if (data == null || data.length < 3) {
            return null;
        }

        if (data[0] == (byte) 0xFF && data[1] == (byte) 0xD8 && data[2] == (byte) 0xFF) {
            return "image/jpeg";
        }

        if (data.length >= 8
                && data[0] == (byte) 0x89
                && data[1] == (byte) 0x50
                && data[2] == (byte) 0x4E
                && data[3] == (byte) 0x47
                && data[4] == (byte) 0x0D
                && data[5] == (byte) 0x0A
                && data[6] == (byte) 0x1A
                && data[7] == (byte) 0x0A) {
            return "image/png";
        }

        if (data.length >= 12
                && data[0] == (byte) 0x52
                && data[1] == (byte) 0x49
                && data[2] == (byte) 0x46
                && data[3] == (byte) 0x46
                && data[8] == (byte) 0x57
                && data[9] == (byte) 0x45
                && data[10] == (byte) 0x42
                && data[11] == (byte) 0x50) {
            return "image/webp";
        }

        return null;
    }

    private AiConversation saveConversation(AiConversation conversation) {
        try {
            return conversationRepository.saveAndFlush(conversation);
        } catch (OptimisticLockingFailureException exception) {
            throw new BusinessException(AiChatErrorCode.AI_CONVERSATION_VERSION_CONFLICT);
        }
    }

    private void validateVersion(Long expected, Long actual) {
        if (!Objects.equals(expected, actual)) {
            throw new BusinessException(AiChatErrorCode.AI_CONVERSATION_VERSION_CONFLICT);
        }
    }

    private Integer normalizeTokenCount(Integer value) {
        return value == null ? null : Math.max(value, 0);
    }

    private String stripToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    private record AuthenticatedExchange(
            UUID conversationId,
            UUID userMessageId,
            UUID assistantMessageId,
            AiProviderRequest providerRequest,
            AiChatResponse completedResponse,
            boolean retry
    ) {
        static AuthenticatedExchange pending(
                UUID conversationId,
                UUID userMessageId,
                UUID assistantMessageId,
                AiProviderRequest providerRequest,
                boolean retry
        ) {
            return new AuthenticatedExchange(
                    conversationId,
                    userMessageId,
                    assistantMessageId,
                    providerRequest,
                    null,
                    retry
            );
        }

        static AuthenticatedExchange completed(AiChatResponse response) {
            return new AuthenticatedExchange(null, null, null, null, response, true);
        }
    }
}
