package com.elca.elcaconnect.aichat.provider.groq;

import com.elca.elcaconnect.aichat.config.GroqProperties;
import com.elca.elcaconnect.aichat.error.AiChatErrorCode;
import com.elca.elcaconnect.aichat.provider.AiProviderException;
import com.elca.elcaconnect.aichat.provider.model.*;
import com.elca.elcaconnect.media.service.MediaFileService;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.ai.provider",
        name = "enabled",
        havingValue = "true"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroqAiProviderClient implements AiProviderClient {
    static final int MAX_IMAGES = 3;
    static final long MAX_TOTAL_IMAGE_BYTES = 20L * 1024L * 1024L;
    static final Set<String> SUPPORTED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    RestClient groqRestClient;
    GroqProperties groqProperties;
    MediaFileService mediaFileService;

    @Override
    public AiProviderResponse generate(AiProviderRequest request) {
        validateRequest(request);
        GroqChatCompletionRequest groqRequest = new GroqChatCompletionRequest(
                        groqProperties.getModel(),
                        mapMessages(request.messages()),
                        groqProperties.getTemperature(),
                        groqProperties.getTopP(),
                        groqProperties.getMaxCompletionTokens(),
                        groqProperties.getReasoningEffort(),
                        false);

        try {
            GroqChatCompletionResponse response = groqRestClient
                            .post()
                            .uri("/chat/completions")
                            .body(groqRequest)
                            .retrieve()
                            .body(GroqChatCompletionResponse.class);

            return mapResponse(response);

        } catch (RestClientResponseException exception) {
            throw mapHttpException(exception);

        } catch (ResourceAccessException exception) {
            log.warn("Groq request timed out or could not connect");
            throw new AiProviderException(AiChatErrorCode.AI_PROVIDER_TIMEOUT, exception);

        } catch (AiProviderException exception) {
            throw exception;

        } catch (RuntimeException exception) {
            log.error("Unexpected error while calling Groq", exception);

            throw new AiProviderException(AiChatErrorCode.AI_PROVIDER_UNAVAILABLE, exception);
        }
    }

    private void validateRequest(AiProviderRequest request) {
        if (request == null || request.messages() == null
                || request.messages().isEmpty()) {
            throw new AiProviderException(AiChatErrorCode.AI_PROVIDER_REQUEST_INVALID);
        }

        List<AiProviderAttachment> attachments =
                request.messages()
                        .stream()
                        .flatMap(message -> message.attachments().stream())
                        .toList();

        if (attachments.size() > MAX_IMAGES) {
            throw new AiProviderException(AiChatErrorCode.AI_ATTACHMENT_LIMIT_EXCEEDED);
        }

        long totalFileSize = 0L;

        for (AiProviderAttachment attachment : attachments) {
            validateAttachmentType(attachment);

            if (attachment.fileSize() != null) {
                totalFileSize += attachment.fileSize();
            }
        }

        if (totalFileSize > MAX_TOTAL_IMAGE_BYTES) {
            throw new AiProviderException(AiChatErrorCode.AI_ATTACHMENT_SIZE_EXCEEDED);
        }
    }

    private void validateAttachmentType(AiProviderAttachment attachment) {
        String mimeType = attachment.mimeType();

        if (mimeType == null) {
            throw new AiProviderException(AiChatErrorCode.AI_ATTACHMENT_TYPE_NOT_SUPPORTED);
        }

        String normalizedMimeType = mimeType.toLowerCase(Locale.ROOT);

        if (!SUPPORTED_IMAGE_TYPES.contains(normalizedMimeType)) {
            throw new AiProviderException(AiChatErrorCode.AI_ATTACHMENT_TYPE_NOT_SUPPORTED);
        }
    }

    private List<GroqMessage> mapMessages(List<AiProviderMessage> messages) {
        return messages.stream()
                .map(this::mapMessage)
                .toList();
    }

    private GroqMessage mapMessage(AiProviderMessage message) {
        String role = mapRole(message.role());

        if (message.attachments().isEmpty()) {
            return new GroqMessage(role, message.content());
        }

        List<GroqContentPart> contentParts = new ArrayList<>();

        if (message.content() != null && !message.content().isBlank()) {
            contentParts.add(GroqContentPart.text(message.content()));
        }

        for (AiProviderAttachment attachment : message.attachments()) {
            contentParts.add(GroqContentPart.imageUrl(resolveImageUrl(attachment)));
        }

        return new GroqMessage(role, contentParts);
    }

    private String resolveImageUrl(AiProviderAttachment attachment) {
        if (attachment.inlineDataUrl() != null && !attachment.inlineDataUrl().isBlank()) {
            return attachment.inlineDataUrl();
        }

        if (attachment.mediaFileId() == null) {
            throw new AiProviderException(AiChatErrorCode.AI_PROVIDER_REQUEST_INVALID);
        }

        return mediaFileService.createReadUrl(attachment.mediaFileId());
    }

    private String mapRole(AiProviderMessageRole role) {
        return switch (role) {
            case SYSTEM -> "system";
            case USER -> "user";
            case ASSISTANT -> "assistant";
        };
    }

    private AiProviderResponse mapResponse(
            GroqChatCompletionResponse response
    ) {
        if (response == null || response.choices() == null
                || response.choices().isEmpty()
                || response.choices().getFirst().message() == null) {
            throw new AiProviderException(AiChatErrorCode.AI_RESPONSE_EMPTY);
        }

        String content = normalizeNullable(response
                                .choices()
                                .getFirst()
                                .message()
                                .content());

        if (content == null) {
            throw new AiProviderException(AiChatErrorCode.AI_RESPONSE_EMPTY);
        }

        Integer inputTokens = null;
        Integer outputTokens = null;

        if (response.usage() != null) {
            inputTokens = response.usage().promptTokens();
            outputTokens = response.usage().completionTokens();
        }

        String modelName = normalizeNullable(response.model());

        if (modelName == null) {
            modelName = groqProperties.getModel();
        }

        return new AiProviderResponse(content, modelName, inputTokens, outputTokens);
    }

    private AiProviderException mapHttpException(RestClientResponseException exception) {
        HttpStatusCode statusCode = exception.getStatusCode();

        log.warn("Groq returned HTTP status {}", statusCode.value());

        if (statusCode.value() == 429) {
            return new AiProviderException(AiChatErrorCode.AI_PROVIDER_RATE_LIMITED, exception);
        }

        if (statusCode.is4xxClientError()) {
            return new AiProviderException(AiChatErrorCode.AI_PROVIDER_REQUEST_INVALID, exception);
        }

        return new AiProviderException(AiChatErrorCode.AI_PROVIDER_UNAVAILABLE, exception);
    }

    private String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record GroqChatCompletionRequest(
            String model,
            List<GroqMessage> messages,
            Double temperature,

            @JsonProperty("top_p")
            Double topP,

            @JsonProperty("max_completion_tokens")
            Integer maxCompletionTokens,

            @JsonProperty("reasoning_effort")
            String reasoningEffort,

            Boolean stream
    ) {
    }

    private record GroqMessage(String role, Object content) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record GroqContentPart(String type, String text,
                                   @JsonProperty("image_url") GroqImageUrl imageUrl) {
        static GroqContentPart text(String text) {
            return new GroqContentPart(
                    "text",
                    text,
                    null
            );
        }

        static GroqContentPart imageUrl(String url) {
            return new GroqContentPart("image_url", null, new GroqImageUrl(url));
        }
    }

    private record GroqImageUrl(String url) {
    }

    private record GroqChatCompletionResponse(String id, String model, List<GroqChoice> choices, GroqUsage usage) {
    }

    private record GroqChoice(Integer index, GroqResponseMessage message,
                              @JsonProperty("finish_reason") String finishReason) {
    }

    private record GroqResponseMessage(String role, String content) {
    }

    private record GroqUsage(@JsonProperty("prompt_tokens") Integer promptTokens,
                             @JsonProperty("completion_tokens") Integer completionTokens,
                             @JsonProperty("total_tokens") Integer totalTokens
    ) {
    }
}
