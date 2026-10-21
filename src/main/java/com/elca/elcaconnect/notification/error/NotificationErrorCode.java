package com.elca.elcaconnect.notification.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum NotificationErrorCode implements ErrorCode {
    FIREBASE_CONFIGURATION_INVALID("FIREBASE_CONFIGURATION_INVALID", "Firebase configuration is invalid.", HttpStatus.INTERNAL_SERVER_ERROR),

    FIREBASE_SEND_FAILED("FIREBASE_SEND_FAILED", "The push notification could not be sent.", HttpStatus.BAD_GATEWAY),

    NOTIFICATION_COMMAND_REQUIRED("NOTIFICATION_COMMAND_REQUIRED", "Notification command is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_ELDER_PROFILE_REQUIRED("NOTIFICATION_ELDER_PROFILE_REQUIRED", "Elder profile is required for this notification.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_TYPE_REQUIRED("NOTIFICATION_TYPE_REQUIRED", "Notification type is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_SEVERITY_REQUIRED("NOTIFICATION_SEVERITY_REQUIRED", "Notification severity is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_SOURCE_TYPE_REQUIRED("NOTIFICATION_SOURCE_TYPE_REQUIRED", "Notification source type is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_SOURCE_ID_REQUIRED("NOTIFICATION_SOURCE_ID_REQUIRED", "Notification source ID is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_DEDUPLICATION_KEY_REQUIRED("NOTIFICATION_DEDUPLICATION_KEY_REQUIRED", "Notification deduplication key is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_TITLE_REQUIRED("NOTIFICATION_TITLE_REQUIRED", "Notification title is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_BODY_REQUIRED("NOTIFICATION_BODY_REQUIRED", "Notification body is required.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_CONTENT_INVALID("NOTIFICATION_CONTENT_INVALID", "Notification content is invalid.", HttpStatus.BAD_REQUEST),

    NOTIFICATION_NOT_FOUND("NOTIFICATION_NOT_FOUND", "Notification was not found.", HttpStatus.NOT_FOUND);

    String code;
    String defaultMessage;
    HttpStatus httpStatus;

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
