package com.elca.elcaconnect.wearable.dto.response;

import java.util.UUID;

public record WearableDeviceMeResponse(
        UUID deviceId,
        UUID elderProfileId,
        String hardwareUid,
        Integer credentialVersion
) {
}
