package com.elca.elcaconnect.healthmeasurement.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementResponse;
import com.elca.elcaconnect.healthmeasurement.service.HealthMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME;

@RestController
@RequestMapping("/api/v1/elder-profiles/{elderProfileId}/health-measurements")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Health Measurements", description = "Xem dữ liệu sức khỏe của hồ sơ người lớn tuổi")
public class HealthMeasurementController {
    HealthMeasurementService healthMeasurementService;

    @GetMapping
    @Operation(summary = "Lấy lịch sử dữ liệu sức khỏe")
    public ResponseEntity<ApiResponse<Page<HealthMeasurementResponse>>> getMeasurements(
            @PathVariable UUID elderProfileId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DATE_TIME)
            Instant from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DATE_TIME)
            Instant to,

            @ParameterObject
            @PageableDefault(size = 50, sort = "measuredAt", direction = DESC) Pageable pageable) {
        Page<HealthMeasurementResponse> response = healthMeasurementService
                .getMeasurements(elderProfileId, from, to, pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/latest")
    @Operation(summary = "Lấy chỉ số sức khỏe mới nhất")
    public ResponseEntity<ApiResponse<HealthMeasurementResponse>> getLatestMeasurement(@PathVariable UUID elderProfileId) {
        HealthMeasurementResponse response = healthMeasurementService.getLatestMeasurement(elderProfileId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
