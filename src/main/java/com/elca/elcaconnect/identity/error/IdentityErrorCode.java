package com.elca.elcaconnect.identity.error;

import com.elca.elcaconnect.common.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum IdentityErrorCode implements ErrorCode {
    INVALID_IDENTITY_TOKEN("IDENTITY_INVALID_TOKEN",
            "The authenticated token is missing required user information", HttpStatus.UNAUTHORIZED),

    APP_USER_NOT_ACTIVE("IDENTITY_USER_NOT_ACTIVE",
            "The user account is not active", HttpStatus.FORBIDDEN),

    APP_USER_NOT_FOUND("IDENTITY_APP_USER_NOT_FOUND",
                "Application user profile was not found", HttpStatus.NOT_FOUND),

    ADMIN_SELF_STATUS_CHANGE_NOT_ALLOWED("IDENTITY_ADMIN_SELF_STATUS_CHANGE_NOT_ALLOWED",
                "Administrators cannot deactivate or block their own account", HttpStatus.CONFLICT),

    INVALID_STATUS_TRANSITION("IDENTITY_INVALID_STATUS_TRANSITION",
                "The requested account status transition is not allowed", HttpStatus.CONFLICT),

    APP_USER_NOT_INITIALIZED("IDENTITY_APP_USER_NOT_INITIALIZED",
                "Application user profile has not been initialized.", HttpStatus.FORBIDDEN),

    ACCOUNT_INACTIVE("IDENTITY_ACCOUNT_INACTIVE",
                "This account is inactive.", HttpStatus.FORBIDDEN),

    ACCOUNT_BLOCKED("IDENTITY_ACCOUNT_BLOCKED",
                "This account has been blocked.", HttpStatus.FORBIDDEN),

    AUTHENTICATION_REQUIRED("AUTHENTICATION_REQUIRED",
                "Authentication is required.", HttpStatus.UNAUTHORIZED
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
