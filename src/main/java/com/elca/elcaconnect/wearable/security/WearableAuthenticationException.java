package com.elca.elcaconnect.wearable.security;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WearableAuthenticationException extends RuntimeException {
    private final String code;
    private final HttpStatus httpStatus;

    public WearableAuthenticationException(String code, String message, HttpStatus httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public static WearableAuthenticationException invalidCredential() {
        return new WearableAuthenticationException(
                "WEARABLE_CREDENTIAL_INVALID",
                "Thông tin xác thực thiết bị không hợp lệ.",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static WearableAuthenticationException inactive() {
        return new WearableAuthenticationException(
                "WEARABLE_DEVICE_NOT_ACTIVE",
                "Thiết bị đang bị tạm ngừng.",
                HttpStatus.FORBIDDEN
        );
    }

    public static WearableAuthenticationException revoked() {
        return new WearableAuthenticationException(
                "WEARABLE_DEVICE_REVOKED",
                "Quyền truy cập của thiết bị đã bị thu hồi.",
                HttpStatus.FORBIDDEN
        );
    }
}
