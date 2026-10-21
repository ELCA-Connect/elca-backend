package com.elca.elcaconnect.notification.dto.request;

import com.elca.elcaconnect.notification.enums.PushPlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.notification.error.validation.PushSubscriptionValidationCode.*;

public record PushSubscriptionRegisterRequest(
        @NotBlank(message = FIREBASE_INSTALLATION_ID_REQUIRED)
        @Size(max = 255, message = FIREBASE_INSTALLATION_ID_TOO_LONG)
        @Pattern(regexp = "^\\S+$", message = FIREBASE_INSTALLATION_ID_INVALID)
        String firebaseInstallationId,

        @NotBlank(message = DEVICE_ID_REQUIRED)
        @Size(max = 255, message = DEVICE_ID_TOO_LONG)
        @Pattern(regexp = "^\\S+$", message = DEVICE_ID_INVALID)
        String deviceId,

        @Size(max = 200, message = DEVICE_NAME_TOO_LONG)
        String deviceName,

        @NotNull(message = PLATFORM_REQUIRED)
        PushPlatform platform,

        @Size(max = 50, message = APP_VERSION_TOO_LONG)
        String appVersion
) {
    @Override
    public String toString() {
        return "PushSubscriptionRegisterRequest[" +
                "firebaseInstallationId=***MASKED***" +
                ", deviceId=" + deviceId +
                ", deviceName=" + deviceName +
                ", platform=" + platform +
                ", appVersion=" + appVersion +
                ']';
    }
}
