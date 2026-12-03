package com.elca.elcaconnect.wearable.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.elca.elcaconnect.wearable.error.validation.WearableValidationMessage.*;

public record WearableDeviceRegistrationRequest(
        @NotBlank(message = HARDWARE_UID_REQUIRED)
        @Pattern(regexp = "^[A-Fa-f0-9:-]{12,64}$", message = HARDWARE_UID_INVALID)
        String hardwareUid,

        @NotBlank(message = DISPLAY_NAME_REQUIRED)
        @Size(max = 100, message = DISPLAY_NAME_INVALID)
        String displayName,

        @Size(max = 50, message = FIRMWARE_VERSION_INVALID)
        String firmwareVersion
) {
}
