package com.elca.elcaconnect.wearable.dto.request;

import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.wearable.error.validation.EmergencyAlertValidationMessage.RESOLUTION_NOTE_TOO_LONG;

public record EmergencyAlertResolveRequest(
        @Size(max = 1000, message = RESOLUTION_NOTE_TOO_LONG)
        String resolutionNote
) {
}
