package com.elca.elcaconnect.wearable.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.wearable.currentdevice.CurrentWearableDeviceProvider;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceMeResponse;
import com.elca.elcaconnect.wearable.security.WearableDevicePrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/device")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Wearable Device API", description = "API được gọi trực tiếp từ thiết bị ESP32")
public class DeviceSelfController {
    CurrentWearableDeviceProvider currentDeviceProvider;

    @GetMapping("/me")
    @Operation(summary = "Kiểm tra xác thực thiết bị")
    public ResponseEntity<ApiResponse<WearableDeviceMeResponse>> getCurrentDevice() {

        WearableDevicePrincipal principal = currentDeviceProvider.requireCurrentDevice();

        WearableDeviceMeResponse response = new WearableDeviceMeResponse(
                        principal.deviceId(),
                        principal.elderProfileId(),
                        principal.hardwareUid(),
                        principal.credentialVersion());

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
