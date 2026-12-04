package com.elca.elcaconnect.healthmeasurement.dto.response;

import java.time.Instant;
import java.util.UUID;

public record HealthMeasurementResponse(
        UUID measurementId,
        UUID sampleId,

        UUID deviceId,
        UUID elderProfileId,

        Integer heartRateBpm,
        Integer spo2Percent,

        Instant measuredAt,
        Instant receivedAt,

        Long deviceUptimeMs,
        Instant createdAt
) {
}
