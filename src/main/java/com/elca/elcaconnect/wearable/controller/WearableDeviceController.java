package com.elca.elcaconnect.wearable.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.wearable.dto.request.WearableDeviceRegistrationRequest;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceRegistrationResponse;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceResponse;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import com.elca.elcaconnect.wearable.service.WearableDeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/elder-profiles/{elderProfileId}/devices")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Wearable Devices", description = "Quản lý thiết bị đeo của hồ sơ người lớn tuổi")
public class WearableDeviceController {
    WearableDeviceService wearableDeviceService;

    @PostMapping
    @Operation(summary = "Đăng ký thiết bị đeo")
    public ResponseEntity<ApiResponse<WearableDeviceRegistrationResponse>> registerDevice(@PathVariable UUID elderProfileId,
                                                                                          @Valid @RequestBody WearableDeviceRegistrationRequest request) {
        WearableDeviceRegistrationResponse response = wearableDeviceService.registerDevice(elderProfileId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký thiết bị thành công.", response));
    }

    @GetMapping @Operation(summary = "Lấy danh sách thiết bị đeo"
    )
    public ResponseEntity<ApiResponse<List<WearableDeviceResponse>>> getDevices(@PathVariable UUID elderProfileId,
                                                                                @RequestParam(required = false) WearableDeviceStatus status) {
        List<WearableDeviceResponse> response = wearableDeviceService.getDevices(elderProfileId, status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{deviceId}")
    @Operation(summary = "Xem chi tiết thiết bị đeo")
    public ResponseEntity<ApiResponse<WearableDeviceResponse>> getDevice(@PathVariable UUID elderProfileId,
                                                                         @PathVariable UUID deviceId) {
        WearableDeviceResponse response = wearableDeviceService.getDevice(elderProfileId, deviceId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{deviceId}/deactivate")
    @Operation(summary = "Tạm ngừng thiết bị đeo")
    public ResponseEntity<ApiResponse<WearableDeviceResponse>> deactivateDevice(@PathVariable UUID elderProfileId,
                                                                                @PathVariable UUID deviceId) {
        WearableDeviceResponse response = wearableDeviceService.deactivateDevice(elderProfileId, deviceId);
        return ResponseEntity.ok(ApiResponse.success("Đã tạm ngừng thiết bị.", response));
    }

    @PostMapping("/{deviceId}/credentials/rotate")
    @Operation(summary = "Cấp lại credential cho thiết bị")
    public ResponseEntity<ApiResponse<WearableDeviceRegistrationResponse>> rotateCredential(@PathVariable UUID elderProfileId,
                                                                                            @PathVariable UUID deviceId) {
        WearableDeviceRegistrationResponse response = wearableDeviceService.rotateCredential(elderProfileId, deviceId);
        return ResponseEntity.ok(ApiResponse.success("Đã cấp credential mới cho thiết bị.", response));
    }

    @DeleteMapping("/{deviceId}")
    @Operation(summary = "Thu hồi vĩnh viễn thiết bị")
    public ResponseEntity<ApiResponse<WearableDeviceResponse>> revokeDevice(@PathVariable UUID elderProfileId,
                                                                            @PathVariable UUID deviceId) {
        WearableDeviceResponse response = wearableDeviceService.revokeDevice(elderProfileId, deviceId);
        return ResponseEntity.ok(ApiResponse.success("Đã thu hồi thiết bị.", response));
    }
}
