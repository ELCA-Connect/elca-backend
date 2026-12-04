package com.elca.elcaconnect.healthmeasurement.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HealthMeasurementValidationMessage {
    public static final String SAMPLES_REQUIRED =
            "HEALTH_MEASUREMENT_SAMPLES_REQUIRED";

    public static final String BATCH_TOO_LARGE =
            "HEALTH_MEASUREMENT_BATCH_TOO_LARGE";

    public static final String SAMPLE_ID_REQUIRED =
            "HEALTH_MEASUREMENT_SAMPLE_ID_REQUIRED";

    public static final String HEART_RATE_REQUIRED =
            "HEALTH_MEASUREMENT_HEART_RATE_REQUIRED";

    public static final String HEART_RATE_INVALID =
            "HEALTH_MEASUREMENT_HEART_RATE_INVALID";

    public static final String SPO2_REQUIRED =
            "HEALTH_MEASUREMENT_SPO2_REQUIRED";

    public static final String SPO2_INVALID =
            "HEALTH_MEASUREMENT_SPO2_INVALID";

    public static final String MEASURED_AT_REQUIRED =
            "HEALTH_MEASUREMENT_MEASURED_AT_REQUIRED";

    public static final String DEVICE_UPTIME_REQUIRED =
            "HEALTH_MEASUREMENT_DEVICE_UPTIME_REQUIRED";

    public static final String DEVICE_UPTIME_INVALID =
            "HEALTH_MEASUREMENT_DEVICE_UPTIME_INVALID";

    public static final String SAMPLE_REQUIRED =
            "HEALTH_MEASUREMENT_SAMPLE_REQUIRED";
}
