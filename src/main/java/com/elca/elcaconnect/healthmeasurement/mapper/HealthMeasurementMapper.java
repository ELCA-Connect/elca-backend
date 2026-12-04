package com.elca.elcaconnect.healthmeasurement.mapper;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.healthmeasurement.dto.request.HealthMeasurementSampleRequest;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementResponse;
import com.elca.elcaconnect.healthmeasurement.entity.HealthMeasurement;
import com.elca.elcaconnect.wearable.entity.WearableDevice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface HealthMeasurementMapper {
    @Mapping(target = "measurementId", ignore = true)
    @Mapping(target = "sampleId", source = "sample.sampleId")
    @Mapping(target = "device", source = "device")
    @Mapping(target = "elderProfile", source = "elderProfile")
    @Mapping(target = "heartRateBpm", source = "sample.heartRateBpm")
    @Mapping(target = "spo2Percent", source = "sample.spo2Percent")
    @Mapping(target = "measuredAt", source = "sample.measuredAt")
    @Mapping(target = "receivedAt", source = "receivedAt")
    @Mapping(target = "deviceUptimeMs", source = "sample.deviceUptimeMs")
    @Mapping(target = "createdAt", ignore = true)
    HealthMeasurement toEntity(
            HealthMeasurementSampleRequest sample,
            WearableDevice device,
            ElderProfile elderProfile,
            Instant receivedAt
    );

    @Mapping(target = "deviceId", source = "device.deviceId")
    @Mapping(target = "elderProfileId", source = "elderProfile.id")
    HealthMeasurementResponse toResponse(HealthMeasurement measurement);
}
