package com.elca.elcaconnect.identity.dto;

import com.elca.elcaconnect.common.validation.ValidationCodes;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Pattern(regexp = "^(?=.*\\S).+$", message = ValidationCodes.FIRST_NAME_BLANK)
        @Size(max = 100, message = ValidationCodes.FIRST_NAME_TOO_LONG)
        String firstName,

        @Pattern(regexp = "^(?=.*\\S).+$", message = ValidationCodes.LAST_NAME_BLANK)
        @Size(max = 100, message = ValidationCodes.LAST_NAME_TOO_LONG)
        String lastName,

        @Pattern(regexp = "^(\\+84|0)[0-9]{9}$", message = ValidationCodes.PHONE_NUMBER_INVALID)
        String phoneNumber
) {
}
