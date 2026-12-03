package com.elca.elcaconnect.wearable.security;

import java.util.UUID;

public record WearableDevicePrincipal(
        UUID deviceId,
        UUID elderProfileId,
        String hardwareUid,
        Integer credentialVersion
) {
}
