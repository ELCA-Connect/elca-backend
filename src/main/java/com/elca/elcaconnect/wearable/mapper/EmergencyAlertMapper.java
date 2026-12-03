package com.elca.elcaconnect.wearable.mapper;

import com.elca.elcaconnect.wearable.dto.response.EmergencyAlertResponse;
import com.elca.elcaconnect.wearable.entity.EmergencyAlert;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmergencyAlertMapper {

    @Mapping(target = "deviceId", source = "device.deviceId")
    @Mapping(target = "elderProfileId", source = "elderProfile.id")
    EmergencyAlertResponse toResponse(EmergencyAlert alert);
}
