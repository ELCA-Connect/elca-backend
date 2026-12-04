package com.elca.elcaconnect.healthmeasurement.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.healthmeasurement.dto.request.HealthMeasurementBatchRequest;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementBatchResponse;
import com.elca.elcaconnect.healthmeasurement.service.HealthMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/device/health-measurements")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Device Health Measurements", description = "API dành cho thiết bị đeo gửi dữ liệu sức khỏe")
public class DeviceHealthMeasurementController {
    HealthMeasurementService healthMeasurementService;

    @PostMapping
    @Operation(summary = "Gửi batch dữ liệu sức khỏe từ thiết bị đeo")
    public ResponseEntity<ApiResponse<HealthMeasurementBatchResponse>> ingestBatch(@Valid @RequestBody HealthMeasurementBatchRequest request) {
        HealthMeasurementBatchResponse response = healthMeasurementService.ingestBatch(request);

        return ResponseEntity.ok
                (ApiResponse.success("Health measurements processed successfully.", response));
    }
}
