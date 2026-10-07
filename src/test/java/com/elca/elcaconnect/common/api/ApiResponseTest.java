package com.elca.elcaconnect.common.api;

import com.elca.elcaconnect.common.error.CommonErrorCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ApiResponseTest {
    private static final String TRACE_ID = "test-trace-id";

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void successShouldCreateSuccessfulResponse() {
        MDC.put("traceId", TRACE_ID);
        ApiResponse<String> response = ApiResponse.success("test-data");

        assertThat(response.success()).isTrue();
        assertThat(response.code()).isEqualTo(CommonErrorCode.SUCCESS.code());
        assertThat(response.message()).isEqualTo(CommonErrorCode.SUCCESS.defaultMessage());
        assertThat(response.data()).isEqualTo("test-data");
        assertThat(response.errors()).isEmpty();
        assertThat(response.timestamp()).isNotNull();
        assertThat(response.traceId()).isEqualTo(TRACE_ID);
    }

    @Test
    void successShouldUseCustomMessage() {
        ApiResponse<String> response = ApiResponse.success("Profile retrieved successfully.", "test-data");

        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("Profile retrieved successfully.");
        assertThat(response.data()).isEqualTo("test-data");
    }

    @Test
    void failureShouldCreateFailedResponse() {
        MDC.put("traceId", TRACE_ID);

        ApiResponse<Void> response = ApiResponse.failure(CommonErrorCode.VALIDATION_FAILED);

        assertThat(response.success()).isFalse();
        assertThat(response.code()).isEqualTo(CommonErrorCode.VALIDATION_FAILED.code());
        assertThat(response.message()).isEqualTo(CommonErrorCode.VALIDATION_FAILED.defaultMessage());
        assertThat(response.data()).isNull();
        assertThat(response.errors()).isEmpty();
        assertThat(response.traceId()).isEqualTo(TRACE_ID);
    }

    @Test
    void failureShouldCopyProvidedErrors() {
        ApiError error = new ApiError(
                "email",
                "Email",
                "Email must be valid."
        );

        ApiResponse<Void> response =
                ApiResponse.failure(
                        CommonErrorCode.VALIDATION_FAILED,
                        CommonErrorCode.VALIDATION_FAILED.defaultMessage(),
                        List.of(error)
                );

        assertThat(response.errors()).hasSize(1);
        assertThat(response.errors().getFirst().field()).isEqualTo("email");
        assertThat(response.errors().getFirst().message()).isEqualTo("Email must be valid.");
    }

    @Test
    void failureShouldUseEmptyListWhenErrorsAreNull() {
        ApiResponse<Void> response =
                ApiResponse.failure(
                        CommonErrorCode.INVALID_REQUEST,
                        CommonErrorCode.INVALID_REQUEST.defaultMessage(),
                        null
                );

        assertThat(response.errors()).isNotNull().isEmpty();
    }
}
