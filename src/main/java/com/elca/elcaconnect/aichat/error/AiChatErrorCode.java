package com.elca.elcaconnect.aichat.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum AiChatErrorCode implements ErrorCode {
    AI_CONVERSATION_NOT_FOUND("AI_CONVERSATION_NOT_FOUND", "AI conversation was not found", HttpStatus.NOT_FOUND),

    AI_CONVERSATION_ARCHIVED("AI_CONVERSATION_ARCHIVED", "Archived AI conversation cannot be modified", HttpStatus.CONFLICT),

    AI_CONVERSATION_TITLE_UNCHANGED("AI_CONVERSATION_TITLE_UNCHANGED", "The conversation title has not changed", HttpStatus.BAD_REQUEST),

    AI_CONVERSATION_VERSION_CONFLICT("AI_CONVERSATION_VERSION_CONFLICT", "The conversation was modified by another request", HttpStatus.CONFLICT),

    AI_MESSAGE_NOT_FOUND("AI_MESSAGE_NOT_FOUND", "AI message was not found", HttpStatus.NOT_FOUND),

    AI_MESSAGE_EMPTY("AI_MESSAGE_EMPTY", "A message must contain text or at least one attachment", HttpStatus.BAD_REQUEST),

    AI_MESSAGE_PROCESSING_CONFLICT("AI_MESSAGE_PROCESSING_CONFLICT", "The AI message is no longer being processed", HttpStatus.CONFLICT),

    AI_GUEST_CONVERSATION_NOT_ALLOWED(
            "AI_GUEST_CONVERSATION_NOT_ALLOWED",
            "Guest chat cannot continue a saved conversation",
            HttpStatus.BAD_REQUEST
    ),

    AI_ATTACHMENT_READ_FAILED(
            "AI_ATTACHMENT_READ_FAILED",
            "The image could not be read",
            HttpStatus.BAD_REQUEST
    ),

    AI_PROVIDER_UNAVAILABLE("AI_PROVIDER_UNAVAILABLE", "The AI service is temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE),

    AI_CLIENT_MESSAGE_ID_CONFLICT("AI_CLIENT_MESSAGE_ID_CONFLICT", "The client message ID has already been used for another message", HttpStatus.CONFLICT),

    AI_ASSISTANT_MESSAGE_NOT_FOUND("AI_ASSISTANT_MESSAGE_NOT_FOUND", "The pending assistant message was not found", HttpStatus.NOT_FOUND),

    AI_MESSAGE_STATE_CONFLICT("AI_MESSAGE_STATE_CONFLICT", "The AI message is not in a valid state for this operation", HttpStatus.CONFLICT),

    AI_RESPONSE_EMPTY("AI_RESPONSE_EMPTY", "The AI service returned an empty response", HttpStatus.BAD_GATEWAY),

    AI_CURRENT_MESSAGE_INVALID("AI_CURRENT_MESSAGE_INVALID", "The current AI message is invalid", HttpStatus.INTERNAL_SERVER_ERROR),

    AI_ATTACHMENT_TYPE_NOT_SUPPORTED(
            "AI_ATTACHMENT_TYPE_NOT_SUPPORTED",
            "The selected AI model does not support this attachment type",
            HttpStatus.UNSUPPORTED_MEDIA_TYPE
    ),

    AI_ATTACHMENT_LIMIT_EXCEEDED(
            "AI_ATTACHMENT_LIMIT_EXCEEDED",
            "The selected AI model accepts at most 3 images per request",
            HttpStatus.BAD_REQUEST
    ),

    AI_ATTACHMENT_SIZE_EXCEEDED(
            "AI_ATTACHMENT_SIZE_EXCEEDED",
            "The total attachment size exceeds the AI provider limit",
            HttpStatus.PAYLOAD_TOO_LARGE
    ),

    AI_PROVIDER_RATE_LIMITED(
            "AI_PROVIDER_RATE_LIMITED",
            "The AI service is receiving too many requests. Please try again later",
            HttpStatus.TOO_MANY_REQUESTS
    ),

    AI_PROVIDER_TIMEOUT(
            "AI_PROVIDER_TIMEOUT",
            "The AI service took too long to respond",
            HttpStatus.GATEWAY_TIMEOUT
    ),

    AI_PROVIDER_REQUEST_INVALID(
            "AI_PROVIDER_REQUEST_INVALID",
            "The AI service could not process the request",
            HttpStatus.BAD_GATEWAY
    ),

    AI_CHAT_PROCESSING_FAILED(
            "AI_CHAT_PROCESSING_FAILED",
            "The AI request could not be processed",
            HttpStatus.INTERNAL_SERVER_ERROR
    );

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    AiChatErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String defaultMessage() {
        return defaultMessage;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }

}
