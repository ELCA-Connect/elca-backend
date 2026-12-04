package com.elca.elcaconnect.wearable.error;

import com.elca.elcaconnect.common.error.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum WearableErrorCode implements ErrorCode {
    WEARABLE_DEVICE_NOT_FOUND(
            "WEARABLE_DEVICE_NOT_FOUND",
            "Không tìm thấy thiết bị đeo.",
            HttpStatus.NOT_FOUND
    ),

    WEARABLE_HARDWARE_UID_CONFLICT(
            "WEARABLE_HARDWARE_UID_CONFLICT",
            "Thiết bị này đã được đăng ký.",
            HttpStatus.CONFLICT
    ),

    WEARABLE_DEVICE_NOT_ACTIVE(
            "WEARABLE_DEVICE_NOT_ACTIVE",
            "Thiết bị chưa được kích hoạt.",
            HttpStatus.FORBIDDEN
    ),

    WEARABLE_DEVICE_REVOKED(
            "WEARABLE_DEVICE_REVOKED",
            "Quyền truy cập của thiết bị đã bị thu hồi.",
            HttpStatus.FORBIDDEN
    ),

    WEARABLE_CREDENTIAL_INVALID(
            "WEARABLE_CREDENTIAL_INVALID",
            "Thông tin xác thực thiết bị không hợp lệ.",
            HttpStatus.UNAUTHORIZED
    ),

    EMERGENCY_ALERT_PAYLOAD_INVALID(
            "EMERGENCY_ALERT_PAYLOAD_INVALID",
            "Dữ liệu cảnh báo khẩn cấp không hợp lệ.",
            HttpStatus.BAD_REQUEST
    ),

    EMERGENCY_ALERT_HEALTH_PAIR_INVALID(
            "EMERGENCY_ALERT_HEALTH_PAIR_INVALID",
            "Nhịp tim, SpO2 và tuổi dữ liệu sức khỏe phải được gửi cùng nhau.",
            HttpStatus.BAD_REQUEST
    ),

    EMERGENCY_ALERT_FALL_METRICS_REQUIRED(
            "EMERGENCY_ALERT_FALL_METRICS_REQUIRED",
            "Cảnh báo té ngã thiếu dữ liệu gia tốc hoặc tư thế.",
            HttpStatus.BAD_REQUEST
    ),

    EMERGENCY_ALERT_MANUAL_SOS_METRICS_INVALID(
            "EMERGENCY_ALERT_MANUAL_SOS_METRICS_INVALID",
            "Cảnh báo SOS thủ công không được chứa dữ liệu nhận diện té ngã.",
            HttpStatus.BAD_REQUEST
    ),

    WEARABLE_HARDWARE_UID_INVALID(
            "WEARABLE_HARDWARE_UID_INVALID",
            "Mã phần cứng của thiết bị không hợp lệ.",
            HttpStatus.BAD_REQUEST
    ),

    WEARABLE_STATUS_CHANGE_NOT_ALLOWED(
            "WEARABLE_STATUS_CHANGE_NOT_ALLOWED",
            "Không thể thay đổi trạng thái hiện tại của thiết bị.",
            HttpStatus.CONFLICT
    ),

    EMERGENCY_ALERT_REASON_INVALID(
            "EMERGENCY_ALERT_REASON_INVALID",
            "Lý do cảnh báo không phù hợp với loại sự kiện.",
            HttpStatus.BAD_REQUEST
    ),
    EMERGENCY_ALERT_NOT_FOUND(
            "EMERGENCY_ALERT_NOT_FOUND",
            "Không tìm thấy cảnh báo khẩn cấp.",
            HttpStatus.NOT_FOUND
    ),

    EMERGENCY_ALERT_STATUS_CHANGE_NOT_ALLOWED(
            "EMERGENCY_ALERT_STATUS_CHANGE_NOT_ALLOWED",
            "Không thể thay đổi trạng thái cảnh báo khẩn cấp.",
            HttpStatus.CONFLICT
    ),

    EMERGENCY_ALERT_ALREADY_CLOSED(
            "EMERGENCY_ALERT_ALREADY_CLOSED",
            "Cảnh báo khẩn cấp đã được đóng.",
            HttpStatus.CONFLICT
    );

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String defaultMessage() {
        return defaultMessage;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
