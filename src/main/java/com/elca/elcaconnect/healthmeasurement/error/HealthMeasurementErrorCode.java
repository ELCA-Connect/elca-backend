package com.elca.elcaconnect.healthmeasurement.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum HealthMeasurementErrorCode implements ErrorCode {

    HEALTH_MEASUREMENT_NOT_FOUND(
            "HEALTH_MEASUREMENT_NOT_FOUND",
            "Không tìm thấy dữ liệu sức khỏe.",
            HttpStatus.NOT_FOUND
    ),

    HEALTH_MEASUREMENT_SAMPLE_ID_DUPLICATED(
            "HEALTH_MEASUREMENT_SAMPLE_ID_DUPLICATED",
            "Danh sách có sampleId bị trùng lặp.",
            HttpStatus.BAD_REQUEST
    ),

    HEALTH_MEASUREMENT_SAMPLE_CONFLICT(
            "HEALTH_MEASUREMENT_SAMPLE_CONFLICT",
            "sampleId đã tồn tại nhưng dữ liệu gửi lên không trùng khớp.",
            HttpStatus.CONFLICT
    ),

    HEALTH_MEASUREMENT_MEASURED_AT_INVALID(
            "HEALTH_MEASUREMENT_MEASURED_AT_INVALID",
            "Thời điểm đo dữ liệu sức khỏe không hợp lệ.",
            HttpStatus.BAD_REQUEST
    ),

    HEALTH_MEASUREMENT_TIME_RANGE_INVALID(
            "HEALTH_MEASUREMENT_TIME_RANGE_INVALID",
            "Khoảng thời gian truy vấn dữ liệu sức khỏe không hợp lệ.",
            HttpStatus.BAD_REQUEST
    );

    String code;
    String defaultMessage;
    HttpStatus httpStatus;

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
