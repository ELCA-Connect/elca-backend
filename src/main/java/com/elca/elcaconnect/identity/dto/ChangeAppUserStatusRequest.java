package com.elca.elcaconnect.identity.dto;

import com.elca.elcaconnect.common.validation.ValidationCodes;
import com.elca.elcaconnect.identity.entity.AppUserStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeAppUserStatusRequest(
        @NotNull(message = ValidationCodes.USER_STATUS_REQUIRED)
        AppUserStatus status
) {
}
