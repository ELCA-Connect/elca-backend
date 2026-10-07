package com.elca.elcaconnect.common.error;

import org.springframework.http.HttpStatus;

public interface ErrorCode {
    String code();
    HttpStatus httpStatus();
    String defaultMessage();
}
