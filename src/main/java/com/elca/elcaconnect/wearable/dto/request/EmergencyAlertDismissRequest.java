package com.elca.elcaconnect.wearable.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.wearable.error.validation.EmergencyAlertValidationMessage.DISMISS_REASON_REQUIRED;
import static com.elca.elcaconnect.wearable.error.validation.EmergencyAlertValidationMessage.DISMISS_REASON_TOO_LONG;

public record EmergencyAlertDismissRequest(
        @NotBlank(message = DISMISS_REASON_REQUIRED)
        @Size(max = 1000, message = DISMISS_REASON_TOO_LONG)
        String reason
) {
}
