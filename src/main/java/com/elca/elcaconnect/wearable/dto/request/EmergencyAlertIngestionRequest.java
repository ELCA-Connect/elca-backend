package com.elca.elcaconnect.wearable.dto.request;

import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

import static com.elca.elcaconnect.wearable.error.validation.WearableValidationMessage.*;

public record EmergencyAlertIngestionRequest(
        @NotNull(message = EVENT_ID_REQUIRED)
        UUID eventId,

        @NotNull(message = EVENT_TYPE_REQUIRED)
        EmergencyAlertType eventType,

        @NotBlank(message = EVENT_REASON_REQUIRED)
        @Pattern(regexp = "^[A-Z][A-Z0-9_]{1,79}$", message = EVENT_REASON_INVALID)
        String reason,

        @NotNull(message = DEVICE_WORN_REQUIRED)
        Boolean deviceWorn,

        @Min(value = 20, message = HEART_RATE_INVALID)
        @Max(value = 250, message = HEART_RATE_INVALID)
        Integer lastHeartRate,

        @Min(value = 0, message = SPO2_INVALID)
        @Max(value = 100, message = SPO2_INVALID)
        Integer lastSpO2,

        @PositiveOrZero(message = HEALTH_DATA_AGE_INVALID)
        Long healthDataAgeMs,

        @DecimalMin(value = "0.0", message = PEAK_ACCELERATION_INVALID)
        @DecimalMax(value = "50.0", message = PEAK_ACCELERATION_INVALID)
        BigDecimal peakAccelerationG,

        @DecimalMin(value = "0.0", message = ORIENTATION_CHANGE_INVALID)
        @DecimalMax(value = "180.0", message = ORIENTATION_CHANGE_INVALID)
        BigDecimal orientationChangeDegrees,

        @PositiveOrZero(message = STILLNESS_DURATION_INVALID)
        Long postImpactStillnessMs,

        @NotNull(message = DEVICE_UPTIME_REQUIRED)
        @PositiveOrZero(message = DEVICE_UPTIME_INVALID)
        Long deviceUptimeMs
) {
}
