package com.elca.elcaconnect.healthmeasurement.dto.response;

import java.util.List;

public record HealthMeasurementBatchResponse(
        int receivedCount,
        int createdCount,
        int duplicateCount,
        List<HealthMeasurementResponse> measurements
) {
}
