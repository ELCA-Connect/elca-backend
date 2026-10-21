package com.elca.elcaconnect.notification.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.notification.dto.request.PushSubscriptionRegisterRequest;
import com.elca.elcaconnect.notification.dto.response.PushSubscriptionResponse;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;
import com.elca.elcaconnect.notification.service.PushSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.elca.elcaconnect.notification.error.validation.PushSubscriptionValidationCode.DEVICE_ID_REQUIRED;
import static com.elca.elcaconnect.notification.error.validation.PushSubscriptionValidationCode.DEVICE_ID_TOO_LONG;

@RestController
@RequestMapping("/api/v1/push-subscriptions")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('FAMILY_MEMBER', 'ADMIN')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Push Subscriptions", description = "Quản lý thiết bị nhận push notification")
public class PushSubscriptionController {

    PushSubscriptionService pushSubscriptionService;

    @PostMapping
    @Operation(summary = "Đăng ký hoặc cập nhật FCM token")
    public ResponseEntity<ApiResponse<PushSubscriptionResponse>> register(@Valid @RequestBody
                                                                              PushSubscriptionRegisterRequest request) {
        PushSubscriptionResponse response = pushSubscriptionService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Push subscription registered successfully", response));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách thiết bị của tài khoản hiện tại")
    public ResponseEntity<ApiResponse<List<PushSubscriptionResponse>>> getMySubscriptions(@RequestParam(required = false)
                                                                                              PushSubscriptionStatus status) {
        List<PushSubscriptionResponse> response = pushSubscriptionService.getMySubscriptions(status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{deviceId}")
    @Operation(summary = "Ngừng nhận push trên một thiết bị")
    public ResponseEntity<ApiResponse<Void>> unregister(@PathVariable @NotBlank(message = DEVICE_ID_REQUIRED)
                                                            @Size(max = 255, message = DEVICE_ID_TOO_LONG) String deviceId) {
        pushSubscriptionService.unregister(deviceId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Push subscription unregistered successfully", null));
    }
}
