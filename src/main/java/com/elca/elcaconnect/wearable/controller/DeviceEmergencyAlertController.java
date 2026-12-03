package com.elca.elcaconnect.wearable.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertIngestionRequest;
import com.elca.elcaconnect.wearable.dto.response.EmergencyAlertResponse;
import com.elca.elcaconnect.wearable.service.EmergencyAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/device/emergency-alerts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Wearable Emergency Alerts", description = "API dành cho thiết bị đeo gửi cảnh báo khẩn cấp")
public class DeviceEmergencyAlertController {
    EmergencyAlertService emergencyAlertService;

    @PostMapping
    @Operation(summary = "Gửi cảnh báo khẩn cấp từ thiết bị đeo")
    public ResponseEntity<ApiResponse<EmergencyAlertResponse>> ingestAlert(@Valid @RequestBody EmergencyAlertIngestionRequest request) {
        EmergencyAlertResponse response = emergencyAlertService.ingestAlert(request);
        return ResponseEntity.ok(ApiResponse.success("Emergency alert received successfully.", response));
    }
}
