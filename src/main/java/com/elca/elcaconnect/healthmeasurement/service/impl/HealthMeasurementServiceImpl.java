package com.elca.elcaconnect.healthmeasurement.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.healthmeasurement.dto.request.HealthMeasurementBatchRequest;
import com.elca.elcaconnect.healthmeasurement.dto.request.HealthMeasurementSampleRequest;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementBatchResponse;
import com.elca.elcaconnect.healthmeasurement.dto.response.HealthMeasurementResponse;
import com.elca.elcaconnect.healthmeasurement.entity.HealthMeasurement;
import com.elca.elcaconnect.healthmeasurement.error.HealthMeasurementErrorCode;
import com.elca.elcaconnect.healthmeasurement.mapper.HealthMeasurementMapper;
import com.elca.elcaconnect.healthmeasurement.repository.HealthMeasurementRepository;
import com.elca.elcaconnect.healthmeasurement.repository.specification.HealthMeasurementSpecification;
import com.elca.elcaconnect.healthmeasurement.service.HealthMeasurementService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.wearable.currentdevice.CurrentWearableDeviceProvider;
import com.elca.elcaconnect.wearable.entity.WearableDevice;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import com.elca.elcaconnect.wearable.error.WearableErrorCode;
import com.elca.elcaconnect.wearable.repository.WearableDeviceRepository;
import com.elca.elcaconnect.wearable.security.WearableDevicePrincipal;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HealthMeasurementServiceImpl implements HealthMeasurementService {
    static final Duration MAX_FUTURE_CLOCK_SKEW = Duration.ofMinutes(5);
    static final Duration MAX_SAMPLE_AGE = Duration.ofDays(30);

    HealthMeasurementRepository measurementRepository;
    HealthMeasurementMapper measurementMapper;

    WearableDeviceRepository deviceRepository;
    CurrentWearableDeviceProvider currentDeviceProvider;

    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    @Transactional
    public HealthMeasurementBatchResponse ingestBatch(HealthMeasurementBatchRequest request) {
        WearableDevicePrincipal principal = currentDeviceProvider.requireCurrentDevice();

        WearableDevice device = deviceRepository
                .findByDeviceIdForProcessing(principal.deviceId())
                .orElseThrow(() -> new BusinessException(WearableErrorCode.WEARABLE_DEVICE_NOT_FOUND));

        validateDeviceStatus(device);
        validateBatch(request);

        Instant receivedAt = Instant.now();
        List<HealthMeasurementSampleRequest> samples = request.samples();
        validateMeasurementTimes(samples, receivedAt);

        Set<UUID> sampleIds = samples.stream()
                .map(HealthMeasurementSampleRequest::sampleId)
                .collect(Collectors.toSet());

        List<HealthMeasurement> existingMeasurements = measurementRepository
                .findAllByDevice_DeviceIdAndSampleIdIn(device.getDeviceId(), sampleIds);

        Map<UUID, HealthMeasurement> measurementsBySampleId =
                existingMeasurements.stream()
                        .collect(Collectors.toMap(
                                HealthMeasurement::getSampleId,
                                Function.identity()
                        ));

        List<HealthMeasurement> newMeasurements = new ArrayList<>();

        int duplicateCount = 0;

        for (HealthMeasurementSampleRequest sample : samples) {
            HealthMeasurement existing =
                    measurementsBySampleId.get(sample.sampleId());

            if (existing != null) {
                validateExistingSample(existing, sample);
                duplicateCount++;
                continue;
            }

            HealthMeasurement measurement = measurementMapper.toEntity(
                            sample,
                            device,
                            device.getElderProfile(),
                            receivedAt
                    );

            measurement.setMeasuredAt(normalizeInstant(sample.measuredAt()));
            newMeasurements.add(measurement);
        }

        if (!newMeasurements.isEmpty()) {
            List<HealthMeasurement> savedMeasurements =
                    measurementRepository.saveAllAndFlush(
                            newMeasurements
                    );

            savedMeasurements.forEach(measurement ->
                    measurementsBySampleId.put(
                            measurement.getSampleId(),
                            measurement
                    )
            );
        }

        existingMeasurements.forEach(measurement ->
                measurementsBySampleId.putIfAbsent(
                        measurement.getSampleId(),
                        measurement
                )
        );

        device.setLastSeenAt(receivedAt);
        deviceRepository.saveAndFlush(device);

        List<HealthMeasurementResponse> responses =
                samples.stream()
                        .map(sample -> measurementsBySampleId.get(sample.sampleId()))
                        .map(measurementMapper::toResponse)
                        .toList();

        return new HealthMeasurementBatchResponse(
                samples.size(),
                newMeasurements.size(),
                duplicateCount,
                responses
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HealthMeasurementResponse> getMeasurements(UUID elderProfileId, Instant from, Instant to, Pageable pageable) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());
        validateTimeRange(from, to);

        return measurementRepository.findAll(HealthMeasurementSpecification.byFilters(elderProfileId, from, to), pageable)
                .map(measurementMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public HealthMeasurementResponse getLatestMeasurement(UUID elderProfileId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());

        HealthMeasurement measurement = measurementRepository
                .findFirstByElderProfile_IdOrderByMeasuredAtDesc(elderProfileId)
                .orElseThrow(() -> new BusinessException(HealthMeasurementErrorCode.HEALTH_MEASUREMENT_NOT_FOUND));

        return measurementMapper.toResponse(measurement);
    }

    private void validateDeviceStatus(WearableDevice device) {
        if (device.getStatus() == WearableDeviceStatus.REVOKED) {
            throw new BusinessException(
                    WearableErrorCode.WEARABLE_DEVICE_REVOKED
            );
        }

        if (device.getStatus() != WearableDeviceStatus.ACTIVE) {
            throw new BusinessException(
                    WearableErrorCode.WEARABLE_DEVICE_NOT_ACTIVE
            );
        }
    }

    private void validateBatch(
            HealthMeasurementBatchRequest request
    ) {
        Set<UUID> sampleIds = new HashSet<>();

        for (HealthMeasurementSampleRequest sample : request.samples()) {
            if (!sampleIds.add(sample.sampleId())) {
                throw new BusinessException(
                        HealthMeasurementErrorCode
                                .HEALTH_MEASUREMENT_SAMPLE_ID_DUPLICATED
                );
            }
        }
    }

    private void validateMeasurementTimes(List<HealthMeasurementSampleRequest> samples, Instant receivedAt) {
        Instant maximumAcceptedTime = receivedAt.plus(MAX_FUTURE_CLOCK_SKEW);
        Instant minimumAcceptedTime = receivedAt.minus(MAX_SAMPLE_AGE);

        for (HealthMeasurementSampleRequest sample : samples) {
            Instant measuredAt = sample.measuredAt();

            if (measuredAt.isAfter(maximumAcceptedTime) || measuredAt.isBefore(minimumAcceptedTime)) {
                throw new BusinessException(HealthMeasurementErrorCode.HEALTH_MEASUREMENT_MEASURED_AT_INVALID);
            }
        }
    }

    private void validateExistingSample(HealthMeasurement existing, HealthMeasurementSampleRequest request) {
        boolean sameData =
                Objects.equals(
                        existing.getHeartRateBpm(),
                        request.heartRateBpm()
                )
                        && Objects.equals(
                        existing.getSpo2Percent(),
                        request.spo2Percent()
                )
                        && Objects.equals(
                        existing.getDeviceUptimeMs(),
                        request.deviceUptimeMs()
                )
                        && existing.getMeasuredAt().toEpochMilli()
                        == request.measuredAt().toEpochMilli();

        if (!sameData) {
            throw new BusinessException(HealthMeasurementErrorCode.HEALTH_MEASUREMENT_SAMPLE_CONFLICT);
        }
    }

    private void validateTimeRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BusinessException(HealthMeasurementErrorCode.HEALTH_MEASUREMENT_TIME_RANGE_INVALID);
        }
    }

    private Instant normalizeInstant(Instant value) {
        return Instant.ofEpochMilli(value.toEpochMilli());
    }
}
