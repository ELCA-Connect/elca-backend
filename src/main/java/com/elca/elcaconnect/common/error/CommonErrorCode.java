package com.elca.elcaconnect.common.error;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum CommonErrorCode implements ErrorCode {
    SUCCESS(HttpStatus.OK, "Request completed successfully"),

    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "The request is invalid"),

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "One or more input fields are invalid"),

    MALFORMED_JSON(HttpStatus.BAD_REQUEST, "The request body contains malformed JSON"),

    MISSING_PARAMETER(HttpStatus.BAD_REQUEST, "A required parameter is missing"),

    TYPE_MISMATCH(HttpStatus.BAD_REQUEST, "A request parameter has an invalid type"),

    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "Authentication is required to access this resource"),

    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "The access token is invalid"),

    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "The access token has expired"),

    ACCESS_DENIED(HttpStatus.FORBIDDEN, "You do not have permission to perform this action"),

    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "The requested resource was not found"),

    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "The HTTP method is not supported for this resource"),

    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The request content type is not supported"),

    CONFLICT(HttpStatus.CONFLICT, "The request conflicts with the current resource state"),

    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Please try again later"),

    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later");

    HttpStatus httpStatus;
    String defaultMessage;

    CommonErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    @Override
    public String code() {
        return name();
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }

    @Override
    public String defaultMessage() {
        return defaultMessage;
    }
}
