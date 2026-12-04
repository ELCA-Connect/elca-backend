package com.elca.elcaconnect.healthmeasurement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

import static com.elca.elcaconnect.healthmeasurement.error.validation.HealthMeasurementValidationMessage.*;

public record HealthMeasurementBatchRequest(
        @NotEmpty(message = SAMPLES_REQUIRED)
        @Size(max = 100, message = BATCH_TOO_LARGE)
        List<@NotNull(message = SAMPLE_REQUIRED) @Valid HealthMeasurementSampleRequest> samples
) {
}
