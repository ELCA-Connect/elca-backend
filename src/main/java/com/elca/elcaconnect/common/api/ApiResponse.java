package com.elca.elcaconnect.common.api;

import com.elca.elcaconnect.common.error.CommonErrorCode;
import com.elca.elcaconnect.common.error.ErrorCode;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        List<ApiError> errors,
        Instant timestamp,
        String traceId
) {
    private static final String TRACE_ID_KEY = "traceId";

    public static <T> ApiResponse<T> success(T data) {
        return success(CommonErrorCode.SUCCESS.defaultMessage(), data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, CommonErrorCode.SUCCESS.code(), message, data,
                List.of(),
                Instant.now(),
                currentTraceId());
    }

    public static <T> ApiResponse<T> failure(ErrorCode errorCode) {
        return failure(errorCode, errorCode.defaultMessage(), List.of());
    }

    public static <T> ApiResponse<T> failure(ErrorCode errorCode, String message) {
        return failure(errorCode, message, List.of());
    }

    public static <T> ApiResponse<T> failure(ErrorCode errorCode, String message, List<ApiError> errors) {
        return new ApiResponse<>(false, errorCode.code(), message,
                null,
                errors == null ? List.of() : List.copyOf(errors),
                Instant.now(),
                currentTraceId());
    }

    private static String currentTraceId() {
        String traceId = MDC.get(TRACE_ID_KEY);
        return traceId != null ? traceId : UUID.randomUUID().toString();
    }
}
