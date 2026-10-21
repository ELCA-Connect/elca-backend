package com.elca.elcaconnect.notification.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationMarkAllReadResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationResponse;
import com.elca.elcaconnect.notification.dto.response.NotificationUnreadCountResponse;
import com.elca.elcaconnect.notification.enums.NotificationType;
import com.elca.elcaconnect.notification.service.impl.NotificationInboxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.elca.elcaconnect.notification.error.validation.NotificationValidationCode.PAGE_INVALID;
import static com.elca.elcaconnect.notification.error.validation.NotificationValidationCode.PAGE_SIZE_INVALID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@Tag(name = "Notification Inbox", description = "Quản lý thông báo trong ứng dụng của người dùng")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationInboxController {
    NotificationInboxService notificationInboxService;

    @GetMapping
    @Operation(summary = "Lấy danh sách thông báo của người dùng")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getMyNotifications(@RequestParam(required = false) NotificationType type,
                                                                                      @RequestParam(required = false) Boolean read,
                                                                                      @RequestParam(defaultValue = "0") @Min(value = 0, message = PAGE_INVALID) int page,
                                                                                      @RequestParam(defaultValue = "20") @Min(value = 1, message = PAGE_SIZE_INVALID)
                                                                                          @Max(value = 100, message = PAGE_SIZE_INVALID) int size) {
        Page<NotificationResponse> response = notificationInboxService.getMyNotifications(type, read, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Đếm số thông báo chưa đọc")
    public ResponseEntity<ApiResponse<NotificationUnreadCountResponse>> getUnreadCount() {
        NotificationUnreadCountResponse response = notificationInboxService.getUnreadCount();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{notificationId}")
    @Operation(summary = "Xem chi tiết một thông báo")
    public ResponseEntity<ApiResponse<NotificationResponse>> getMyNotification(@PathVariable UUID notificationId) {
        NotificationResponse response = notificationInboxService.getMyNotification(notificationId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Đánh dấu một thông báo đã đọc")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(@PathVariable UUID notificationId) {
        NotificationResponse response = notificationInboxService.markAsRead(notificationId);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read successfully.", response));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Đánh dấu toàn bộ thông báo đã đọc")
    public ResponseEntity<ApiResponse<NotificationMarkAllReadResponse>> markAllAsRead() {
        NotificationMarkAllReadResponse response = notificationInboxService.markAllAsRead();
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read successfully.", response));
    }
}
