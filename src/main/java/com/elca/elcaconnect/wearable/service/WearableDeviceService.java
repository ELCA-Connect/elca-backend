package com.elca.elcaconnect.wearable.service;

import com.elca.elcaconnect.wearable.dto.request.WearableDeviceRegistrationRequest;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceRegistrationResponse;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceResponse;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;

import java.util.List;
import java.util.UUID;

public interface WearableDeviceService {
    WearableDeviceRegistrationResponse registerDevice(UUID elderProfileId, WearableDeviceRegistrationRequest request);

    List<WearableDeviceResponse> getDevices(UUID elderProfileId, WearableDeviceStatus status);

    WearableDeviceResponse getDevice(UUID elderProfileId, UUID deviceId);

    WearableDeviceResponse deactivateDevice(UUID elderProfileId, UUID deviceId);

    WearableDeviceRegistrationResponse rotateCredential(UUID elderProfileId, UUID deviceId);

    WearableDeviceResponse revokeDevice(UUID elderProfileId, UUID deviceId);
}
