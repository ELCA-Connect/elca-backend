package com.elca.elcaconnect.wearable.mapper;

import com.elca.elcaconnect.wearable.dto.response.WearableDeviceRegistrationResponse;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceResponse;
import com.elca.elcaconnect.wearable.entity.WearableDevice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WearableDeviceMapper {
    @Mapping(target = "elderProfileId", source = "elderProfile.id")
    WearableDeviceResponse toResponse(WearableDevice device);

    @Mapping(target = "elderProfileId", source = "device.elderProfile.id")
    @Mapping(target = "deviceToken", source = "deviceToken")
    WearableDeviceRegistrationResponse toRegistrationResponse(WearableDevice device, String deviceToken);
}
