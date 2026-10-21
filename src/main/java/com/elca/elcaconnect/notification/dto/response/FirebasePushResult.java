package com.elca.elcaconnect.notification.dto.response;

public record FirebasePushResult(
        boolean success,
        String providerMessageId,
        String errorCode,
        String errorMessage,
        boolean invalidInstallation
) {
    public static FirebasePushResult success(String providerMessageId) {
        return new FirebasePushResult(
                true,
                providerMessageId,
                null,
                null,
                false
        );
    }

    public static FirebasePushResult failure(String errorCode, String errorMessage, boolean invalidInstallation) {
        return new FirebasePushResult(
                false,
                null,
                errorCode,
                errorMessage,
                invalidInstallation
        );
    }
}
