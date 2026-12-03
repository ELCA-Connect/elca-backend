package com.elca.elcaconnect.wearable.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WearableValidationMessage {
    public static final String HARDWARE_UID_REQUIRED =
            "WEARABLE_HARDWARE_UID_REQUIRED";

    public static final String HARDWARE_UID_INVALID =
            "WEARABLE_HARDWARE_UID_INVALID";

    public static final String DISPLAY_NAME_REQUIRED =
            "WEARABLE_DISPLAY_NAME_REQUIRED";

    public static final String DISPLAY_NAME_INVALID =
            "WEARABLE_DISPLAY_NAME_INVALID";

    public static final String FIRMWARE_VERSION_INVALID =
            "WEARABLE_FIRMWARE_VERSION_INVALID";

    public static final String EVENT_ID_REQUIRED =
            "EMERGENCY_EVENT_ID_REQUIRED";

    public static final String EVENT_TYPE_REQUIRED =
            "EMERGENCY_EVENT_TYPE_REQUIRED";

    public static final String EVENT_REASON_REQUIRED =
            "EMERGENCY_EVENT_REASON_REQUIRED";

    public static final String EVENT_REASON_INVALID =
            "EMERGENCY_EVENT_REASON_INVALID";

    public static final String DEVICE_WORN_REQUIRED =
            "EMERGENCY_DEVICE_WORN_REQUIRED";

    public static final String HEART_RATE_INVALID =
            "EMERGENCY_HEART_RATE_INVALID";

    public static final String SPO2_INVALID =
            "EMERGENCY_SPO2_INVALID";

    public static final String HEALTH_DATA_AGE_INVALID =
            "EMERGENCY_HEALTH_DATA_AGE_INVALID";

    public static final String PEAK_ACCELERATION_INVALID =
            "EMERGENCY_PEAK_ACCELERATION_INVALID";

    public static final String ORIENTATION_CHANGE_INVALID =
            "EMERGENCY_ORIENTATION_CHANGE_INVALID";

    public static final String STILLNESS_DURATION_INVALID =
            "EMERGENCY_STILLNESS_DURATION_INVALID";

    public static final String DEVICE_UPTIME_REQUIRED =
            "EMERGENCY_DEVICE_UPTIME_REQUIRED";

    public static final String DEVICE_UPTIME_INVALID =
            "EMERGENCY_DEVICE_UPTIME_INVALID";
}
