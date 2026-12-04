package com.elca.elcaconnect.wearable.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertDismissRequest;
import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertResolveRequest;
import com.elca.elcaconnect.wearable.dto.response.EmergencyAlertResponse;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;
import com.elca.elcaconnect.wearable.service.EmergencyAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/v1/elder-profiles/{elderProfileId}/emergency-alerts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Emergency Alerts", description = "Quản lý cảnh báo khẩn cấp của hồ sơ người lớn tuổi")
public class EmergencyAlertController {
    EmergencyAlertService emergencyAlertService;

    @GetMapping
    @Operation(summary = "Lấy danh sách cảnh báo khẩn cấp")
    public ResponseEntity<ApiResponse<Page<EmergencyAlertResponse>>> getAlerts(@PathVariable UUID elderProfileId,

            @RequestParam(required = false)
            EmergencyAlertStatus status,

            @RequestParam(required = false)
            EmergencyAlertType eventType,

            @ParameterObject
            @PageableDefault(size = 20, sort = "receivedAt", direction = DESC)
            Pageable pageable
    ) {
        Page<EmergencyAlertResponse> response =
                emergencyAlertService.getAlerts(
                        elderProfileId,
                        status,
                        eventType,
                        pageable
                );

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    @GetMapping("/{alertId}")
    @Operation(summary = "Xem chi tiết cảnh báo khẩn cấp")
    public ResponseEntity<ApiResponse<EmergencyAlertResponse>> getAlertById(
            @PathVariable UUID elderProfileId,
            @PathVariable UUID alertId
    ) {
        EmergencyAlertResponse response =
                emergencyAlertService.getAlertById(
                        elderProfileId,
                        alertId
                );

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    @PatchMapping("/{alertId}/acknowledge")
    @Operation(summary = "Xác nhận đã tiếp nhận cảnh báo")
    public ResponseEntity<ApiResponse<EmergencyAlertResponse>> acknowledgeAlert(
            @PathVariable UUID elderProfileId,
            @PathVariable UUID alertId
    ) {
        EmergencyAlertResponse response =
                emergencyAlertService.acknowledgeAlert(
                        elderProfileId,
                        alertId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Emergency alert acknowledged successfully.",
                        response
                )
        );
    }

    @PatchMapping("/{alertId}/resolve")
    @Operation(summary = "Đánh dấu cảnh báo đã được xử lý")
    public ResponseEntity<ApiResponse<EmergencyAlertResponse>> resolveAlert(
            @PathVariable UUID elderProfileId,
            @PathVariable UUID alertId,
            @Valid @RequestBody EmergencyAlertResolveRequest request
    ) {
        EmergencyAlertResponse response =
                emergencyAlertService.resolveAlert(
                        elderProfileId,
                        alertId,
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Emergency alert resolved successfully.",
                        response
                )
        );
    }

    @PatchMapping("/{alertId}/dismiss")
    @Operation(summary = "Đánh dấu cảnh báo nhầm")
    public ResponseEntity<ApiResponse<EmergencyAlertResponse>> dismissAlert(
            @PathVariable UUID elderProfileId,
            @PathVariable UUID alertId,
            @Valid @RequestBody EmergencyAlertDismissRequest request
    ) {
        EmergencyAlertResponse response =
                emergencyAlertService.dismissAlert(
                        elderProfileId,
                        alertId,
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Emergency alert dismissed successfully.",
                        response
                )
        );
    }
}
