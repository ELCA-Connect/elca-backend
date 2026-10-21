package com.elca.elcaconnect.notification.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PushSubscriptionValidationCode {
    public static final String FIREBASE_INSTALLATION_ID_REQUIRED = "PUSH_SUBSCRIPTION_FIREBASE_INSTALLATION_ID_REQUIRED";

    public static final String FIREBASE_INSTALLATION_ID_INVALID = "PUSH_SUBSCRIPTION_FIREBASE_INSTALLATION_ID_INVALID";

    public static final String FIREBASE_INSTALLATION_ID_TOO_LONG = "PUSH_SUBSCRIPTION_FIREBASE_INSTALLATION_ID_TOO_LONG";

    public static final String DEVICE_ID_REQUIRED = "PUSH_SUBSCRIPTION_DEVICE_ID_REQUIRED";

    public static final String DEVICE_ID_INVALID = "PUSH_SUBSCRIPTION_DEVICE_ID_INVALID";

    public static final String DEVICE_ID_TOO_LONG = "PUSH_SUBSCRIPTION_DEVICE_ID_TOO_LONG";

    public static final String DEVICE_NAME_TOO_LONG = "PUSH_SUBSCRIPTION_DEVICE_NAME_TOO_LONG";

    public static final String PLATFORM_REQUIRED = "PUSH_SUBSCRIPTION_PLATFORM_REQUIRED";

    public static final String APP_VERSION_TOO_LONG = "PUSH_SUBSCRIPTION_APP_VERSION_TOO_LONG";
}
