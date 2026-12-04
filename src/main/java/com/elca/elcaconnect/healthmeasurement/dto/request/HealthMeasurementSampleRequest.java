package com.elca.elcaconnect.healthmeasurement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;
import java.util.UUID;

import static com.elca.elcaconnect.healthmeasurement.error.validation.HealthMeasurementValidationMessage.*;

public record HealthMeasurementSampleRequest(
        @NotNull(message = SAMPLE_ID_REQUIRED)
        UUID sampleId,

        @NotNull(message = HEART_RATE_REQUIRED)
        @Min(value = 30, message = HEART_RATE_INVALID)
        @Max(value = 240, message = HEART_RATE_INVALID)
        Integer heartRateBpm,

        @NotNull(message = SPO2_REQUIRED)
        @Min(value = 50, message = SPO2_INVALID)
        @Max(value = 100, message = SPO2_INVALID)
        Integer spo2Percent,

        @NotNull(message = MEASURED_AT_REQUIRED)
        Instant measuredAt,

        @NotNull(message = DEVICE_UPTIME_REQUIRED)
        @PositiveOrZero(message = DEVICE_UPTIME_INVALID)
        Long deviceUptimeMs
) {
}
