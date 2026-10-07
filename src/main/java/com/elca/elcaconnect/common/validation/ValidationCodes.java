package com.elca.elcaconnect.common.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ValidationCodes {
    public static final String FIRST_NAME_BLANK = "FIRST_NAME_BLANK";
    public static final String FIRST_NAME_TOO_LONG = "FIRST_NAME_TOO_LONG";
    public static final String LAST_NAME_BLANK = "LAST_NAME_BLANK";
    public static final String LAST_NAME_TOO_LONG = "LAST_NAME_TOO_LONG";
    public static final String PHONE_NUMBER_INVALID = "PHONE_NUMBER_INVALID";
    public static final String USER_STATUS_REQUIRED = "USER_STATUS_REQUIRED";
}
