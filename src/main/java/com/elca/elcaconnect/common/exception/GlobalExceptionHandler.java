package com.elca.elcaconnect.common.exception;

import com.elca.elcaconnect.common.api.ApiError;
import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.common.error.CommonErrorCode;
import com.elca.elcaconnect.common.error.ErrorCode;
import com.elca.elcaconnect.media.error.MediaErrorCode;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Objects;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException exception) {
        return buildResponse(exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        List<ApiError> errors = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ApiError(
                        error.getField(),
                        Objects.requireNonNullElse(error.getCode(), "Invalid"),
                        Objects.requireNonNullElse(error.getDefaultMessage(), "Invalid value")
                ))
                .toList();

        return buildResponse(CommonErrorCode.VALIDATION_FAILED,
                CommonErrorCode.VALIDATION_FAILED.defaultMessage(), errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException exception
    ) {
        List<ApiError> errors = exception
                .getConstraintViolations()
                .stream()
                .map(violation -> new ApiError(
                        violation.getPropertyPath().toString(),
                        "ConstraintViolation",
                        violation.getMessage()
                ))
                .toList();

        return buildResponse(
                CommonErrorCode.VALIDATION_FAILED,
                CommonErrorCode.VALIDATION_FAILED.defaultMessage(),
                errors
        );
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodValidation(HandlerMethodValidationException exception) {
        return buildResponse(
                CommonErrorCode.VALIDATION_FAILED,
                CommonErrorCode.VALIDATION_FAILED.defaultMessage(),
                List.of()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleMalformedJson(HttpMessageNotReadableException exception) {
        return buildResponse(
                CommonErrorCode.MALFORMED_JSON,
                CommonErrorCode.MALFORMED_JSON.defaultMessage(),
                List.of()
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(MissingServletRequestParameterException exception) {
        ApiError error = new ApiError(
                exception.getParameterName(),
                CommonErrorCode.MISSING_PARAMETER.code(),
                "Parameter " + exception.getParameterName() + " is required"
        );

        return buildResponse(
                CommonErrorCode.MISSING_PARAMETER,
                CommonErrorCode.MISSING_PARAMETER.defaultMessage(),
                List.of(error)
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        ApiError error = new ApiError(exception.getName(),
                CommonErrorCode.TYPE_MISMATCH.code(),
                "Invalid value for parameter " + exception.getName());

        return buildResponse(CommonErrorCode.TYPE_MISMATCH,
                CommonErrorCode.TYPE_MISMATCH.defaultMessage(),
                List.of(error));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(NoResourceFoundException exception) {
        return buildResponse(CommonErrorCode.RESOURCE_NOT_FOUND,
                CommonErrorCode.RESOURCE_NOT_FOUND.defaultMessage(),
                List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException exception) {
        return buildResponse(CommonErrorCode.METHOD_NOT_ALLOWED,
                CommonErrorCode.METHOD_NOT_ALLOWED.defaultMessage(),
                List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException exception) {
        return buildResponse(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE,
                CommonErrorCode.UNSUPPORTED_MEDIA_TYPE.defaultMessage(),
                List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception exception) {
        log.error("Unexpected application error", exception);
        return buildResponse(CommonErrorCode.INTERNAL_SERVER_ERROR,
                CommonErrorCode.INTERNAL_SERVER_ERROR.defaultMessage(),
                List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException exception) {
        ErrorCode errorCode = CommonErrorCode.ACCESS_DENIED;
        return ResponseEntity
                .status(errorCode.httpStatus())
                .body(ApiResponse.failure(errorCode));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException exception) {
        return ResponseEntity
                .status(HttpStatus.CONTENT_TOO_LARGE)
                .body(ApiResponse.failure(MediaErrorCode.MEDIA_FILE_TOO_LARGE));
    }

    private ResponseEntity<ApiResponse<Void>> buildResponse(ErrorCode errorCode,
                                                            String message, List<ApiError> errors) {
        ApiResponse<Void> response = ApiResponse.failure(errorCode, message, errors);
        return ResponseEntity
                .status(errorCode.httpStatus())
                .body(response);
    }
}
