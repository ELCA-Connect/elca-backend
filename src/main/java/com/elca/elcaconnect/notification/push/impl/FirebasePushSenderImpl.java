package com.elca.elcaconnect.notification.push.impl;

import com.elca.elcaconnect.notification.dto.request.FirebasePushMessage;
import com.elca.elcaconnect.notification.dto.response.FirebasePushResult;
import com.elca.elcaconnect.notification.push.FirebasePushSender;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@ConditionalOnProperty(prefix = "app.firebase", name = "enabled", havingValue = "true")
public class FirebasePushSenderImpl implements FirebasePushSender {
    FirebaseMessaging firebaseMessaging;

    @Override
    public FirebasePushResult send(FirebasePushMessage pushMessage) {
        FirebasePushResult validationResult = validatePushMessage(pushMessage);

        if (validationResult != null) {
            return validationResult;
        }

        try {
            Message firebaseMessage = buildFirebaseMessage(pushMessage);
            String providerMessageId = firebaseMessaging.send(firebaseMessage);

            log.info("Firebase push notification sent successfully. providerMessageId={}", providerMessageId);

            return FirebasePushResult.success(providerMessageId
            );
        } catch (FirebaseMessagingException exception) {
            return handleFirebaseException(exception);
        } catch (IllegalArgumentException exception) {
            log.warn("Firebase push message is invalid. reason={}", exception.getMessage());

            return FirebasePushResult.failure(
                    "INVALID_ARGUMENT",
                    "Firebase push message is invalid.",
                    false
            );
        }
    }

    private Message buildFirebaseMessage(FirebasePushMessage pushMessage) {
        Message.Builder messageBuilder = Message.builder()
                .setFid(pushMessage.firebaseInstallationId().strip())
                .setNotification(com.google.firebase.messaging.Notification.builder()
                                .setTitle(pushMessage.title().strip())
                                .setBody(pushMessage.body().strip())
                                .build()
                );

        Map<String, String> data = pushMessage.data();

        if (data != null && !data.isEmpty()) {
            messageBuilder.putAllData(data);
        }

        return messageBuilder.build();
    }

    private FirebasePushResult handleFirebaseException(FirebaseMessagingException exception) {
        MessagingErrorCode messagingErrorCode = exception.getMessagingErrorCode();

        String errorCode = messagingErrorCode == null
                ? "UNKNOWN_FIREBASE_ERROR"
                : messagingErrorCode.name();

        boolean invalidInstallation = messagingErrorCode == MessagingErrorCode.UNREGISTERED;

        log.warn("Firebase push notification failed. errorCode={}, invalidInstallation={}", errorCode, invalidInstallation);
        return FirebasePushResult.failure(errorCode, normalizeErrorMessage(exception.getMessage()), invalidInstallation);
    }

    private FirebasePushResult validatePushMessage(FirebasePushMessage pushMessage) {
        if (pushMessage == null) {
            return invalidMessage("Firebase push message is required.");
        }

        if (isBlank(pushMessage.firebaseInstallationId())) {
            return invalidMessage("Firebase installation ID is required.");
        }

        if (isBlank(pushMessage.title())) {
            return invalidMessage("Notification title is required.");
        }

        if (isBlank(pushMessage.body())) {
            return invalidMessage("Notification body is required.");
        }

        if (containsNullData(pushMessage.data())) {
            return invalidMessage("Notification data must not contain null keys or values.");
        }

        return null;
    }

    private FirebasePushResult invalidMessage(String message) {
        return FirebasePushResult.failure("INVALID_PUSH_MESSAGE", message, false);
    }

    private boolean containsNullData(Map<String, String> data) {
        if (data == null || data.isEmpty()) {
            return false;
        }

        return data.entrySet().stream().anyMatch(entry ->
                        entry.getKey() == null || entry.getValue() == null);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String normalizeErrorMessage(String errorMessage) {
        if (errorMessage == null || errorMessage.isBlank()) {
            return "Firebase Cloud Messaging request failed.";
        }

        String normalized = errorMessage.strip();
        int maxLength = 1000;

        return normalized.length() <= maxLength
                ? normalized
                : normalized.substring(0, maxLength);
    }
}
