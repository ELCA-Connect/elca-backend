package com.elca.elcaconnect.notification.dto.request;

import java.util.Map;

public record FirebasePushMessage(
        String firebaseInstallationId,
        String title,
        String body,
        Map<String, String> data
) {
}
