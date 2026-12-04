package com.elca.elcaconnect.healthmeasurement.service;

import com.elca.elcaconnect.healthmeasurement.dto.request.HealthMeasurementBatchRequest;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementBatchResponse;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;
public interface HealthMeasurementService {
    HealthMeasurementBatchResponse ingestBatch(HealthMeasurementBatchRequest request);

    Page<HealthMeasurementResponse> getMeasurements(
            UUID elderProfileId,
            Instant from,
            Instant to,
            Pageable pageable
    );

    HealthMeasurementResponse getLatestMeasurement(UUID elderProfileId);
}
