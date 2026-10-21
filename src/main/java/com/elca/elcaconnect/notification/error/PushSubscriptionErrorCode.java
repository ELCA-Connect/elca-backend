package com.elca.elcaconnect.notification.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum PushSubscriptionErrorCode implements ErrorCode {

    PUSH_SUBSCRIPTION_CONFLICT("PUSH_SUBSCRIPTION_CONFLICT", "The push subscription could not be registered because of a conflicting device or token.", HttpStatus.CONFLICT);

    String code;
    String defaultMessage;
    HttpStatus httpStatus;

    PushSubscriptionErrorCode(String code, String defaultMessage, HttpStatus httpStatus) {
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
