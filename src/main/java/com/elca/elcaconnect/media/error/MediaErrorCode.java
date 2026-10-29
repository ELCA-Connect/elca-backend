package com.elca.elcaconnect.media.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum MediaErrorCode implements ErrorCode {

    MEDIA_FILE_REQUIRED("MEDIA_FILE_REQUIRED", "A media file is required", HttpStatus.BAD_REQUEST),

    MEDIA_FILE_EMPTY("MEDIA_FILE_EMPTY", "The media file must not be empty", HttpStatus.BAD_REQUEST),

    MEDIA_FILE_TOO_LARGE("MEDIA_FILE_TOO_LARGE", "The media file exceeds the allowed size", HttpStatus.BAD_REQUEST),

    MEDIA_FILE_TYPE_NOT_SUPPORTED("MEDIA_FILE_TYPE_NOT_SUPPORTED", "The media file type is not supported", HttpStatus.BAD_REQUEST),

    MEDIA_FILE_NAME_INVALID("MEDIA_FILE_NAME_INVALID", "The media file name is invalid", HttpStatus.BAD_REQUEST),

    MEDIA_FILE_NOT_FOUND("MEDIA_FILE_NOT_FOUND", "The media file was not found", HttpStatus.NOT_FOUND),

    MEDIA_FILE_UPLOAD_FAILED("MEDIA_FILE_UPLOAD_FAILED", "The media file could not be uploaded",HttpStatus.SERVICE_UNAVAILABLE),

    MEDIA_FILE_DELETE_FAILED("MEDIA_FILE_DELETE_FAILED", "The media file could not be deleted", HttpStatus.SERVICE_UNAVAILABLE),

    MEDIA_FILE_URL_GENERATION_FAILED("MEDIA_FILE_URL_GENERATION_FAILED", "The media file URL could not be generated", HttpStatus.SERVICE_UNAVAILABLE),

    MEDIA_FILE_CHECKSUM_FAILED("MEDIA_FILE_CHECKSUM_FAILED", "The media file could not be processed", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

    MediaErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }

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
