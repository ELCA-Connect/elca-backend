package com.elca.elcaconnect.wearable.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.notification.enums.NotificationSeverity;
import com.elca.elcaconnect.notification.enums.NotificationSourceType;
import com.elca.elcaconnect.notification.enums.NotificationType;
import com.elca.elcaconnect.notification.service.NotificationCreationService;
import com.elca.elcaconnect.notification.service.command.CreateNotificationCommand;
import com.elca.elcaconnect.wearable.currentdevice.CurrentWearableDeviceProvider;
import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertIngestionRequest;
import com.elca.elcaconnect.wearable.dto.response.EmergencyAlertResponse;
import com.elca.elcaconnect.wearable.entity.EmergencyAlert;
import com.elca.elcaconnect.wearable.entity.WearableDevice;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import com.elca.elcaconnect.wearable.error.WearableErrorCode;
import com.elca.elcaconnect.wearable.mapper.EmergencyAlertMapper;
import com.elca.elcaconnect.wearable.repository.EmergencyAlertRepository;
import com.elca.elcaconnect.wearable.repository.WearableDeviceRepository;
import com.elca.elcaconnect.wearable.security.WearableDevicePrincipal;
import com.elca.elcaconnect.wearable.service.EmergencyAlertService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmergencyAlertServiceImpl implements EmergencyAlertService {
    EmergencyAlertRepository alertRepository;
    WearableDeviceRepository deviceRepository;
    EmergencyAlertMapper alertMapper;

    CurrentWearableDeviceProvider currentDeviceProvider;
    NotificationCreationService notificationCreationService;

    @Override
    @Transactional
    public EmergencyAlertResponse ingestAlert(EmergencyAlertIngestionRequest request) {
        WearableDevicePrincipal principal = currentDeviceProvider.requireCurrentDevice();

        WearableDevice device = deviceRepository
                .findByDeviceIdForProcessing(principal.deviceId())
                .orElseThrow(() -> new BusinessException(WearableErrorCode.WEARABLE_DEVICE_NOT_FOUND));

        validateDeviceStatus(device);

        Optional<EmergencyAlert> existingAlert = alertRepository
                .findByDevice_DeviceIdAndEventId(device.getDeviceId(), request.eventId());


        if (existingAlert.isPresent()) {
            return alertMapper.toResponse(existingAlert.get());
        }

        validateRequest(request);
        Instant receivedAt = Instant.now();

        EmergencyAlert alert = EmergencyAlert.builder()
                        .eventId(request.eventId())
                        .device(device)
                        .elderProfile(device.getElderProfile())
                        .eventType(request.eventType())
                        .reason(request.reason())
                        .status(EmergencyAlertStatus.ACTIVE)
                        .deviceWorn(request.deviceWorn())
                        .lastHeartRate(request.lastHeartRate())
                        .lastSpO2(request.lastSpO2())
                        .healthDataAgeMs(request.healthDataAgeMs())
                        .peakAccelerationG(request.peakAccelerationG())
                        .orientationChangeDegrees(request.orientationChangeDegrees())
                        .postImpactStillnessMs(request.postImpactStillnessMs())
                        .deviceUptimeMs(request.deviceUptimeMs())
                        .receivedAt(receivedAt)
                        .build();

        EmergencyAlert savedAlert = alertRepository.saveAndFlush(alert);
        CreateNotificationCommand command = buildNotificationCommand(savedAlert, receivedAt);

        notificationCreationService.createForElder(command);
        return alertMapper.toResponse(savedAlert);
    }

    private void validateDeviceStatus(WearableDevice device) {
        if (device.getStatus() == WearableDeviceStatus.REVOKED) {
            throw new BusinessException(WearableErrorCode.WEARABLE_DEVICE_REVOKED);
        }

        if (device.getStatus() != WearableDeviceStatus.ACTIVE) {
            throw new BusinessException(WearableErrorCode.WEARABLE_DEVICE_NOT_ACTIVE);
        }
    }

    private void validateRequest(EmergencyAlertIngestionRequest request) {
        validateHealthData(request);
        if (request.eventType() == EmergencyAlertType.FALL_DETECTED) {

            validateFallAlert(request);
            return;
        }

        if (request.eventType() == EmergencyAlertType.MANUAL_SOS) {
            validateManualSos(request);
            return;
        }

        throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_PAYLOAD_INVALID);
    }

    private void validateHealthData(EmergencyAlertIngestionRequest request) {
        boolean hasHeartRate = request.lastHeartRate() != null;
        boolean hasSpO2 = request.lastSpO2() != null;
        boolean hasHealthDataAge = request.healthDataAgeMs() != null;
        boolean allProvided = hasHeartRate
                        && hasSpO2
                        && hasHealthDataAge;

        boolean noneProvided = !hasHeartRate
                        && !hasSpO2
                        && !hasHealthDataAge;

        if (!allProvided && !noneProvided) {
            throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_HEALTH_PAIR_INVALID);
        }

        if (!request.deviceWorn() && allProvided) {
            throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_HEALTH_PAIR_INVALID);
        }
    }

    private void validateFallAlert(EmergencyAlertIngestionRequest request) {
        boolean missingFallMetrics = request.peakAccelerationG() == null
                        || request.orientationChangeDegrees() == null
                        || request.postImpactStillnessMs() == null;

        if (missingFallMetrics) {
            throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_FALL_METRICS_REQUIRED);
        }

        if (!"NO_RESPONSE".equals(request.reason())) {
            throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_REASON_INVALID);
        }
    }

    private void validateManualSos(EmergencyAlertIngestionRequest request) {
        boolean hasFallMetrics = request.peakAccelerationG() != null
                        || request.orientationChangeDegrees() != null
                        || request.postImpactStillnessMs() != null;

        if (hasFallMetrics) {
            throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_MANUAL_SOS_METRICS_INVALID);
        }

        if (!"BUTTON_PRESSED".equals(request.reason())) {
            throw new BusinessException(WearableErrorCode.EMERGENCY_ALERT_REASON_INVALID);
        }
    }

    private CreateNotificationCommand buildNotificationCommand(EmergencyAlert alert, Instant occurredAt) {
        UUID alertId = alert.getAlertId();
        String title;
        String body;
        NotificationType notificationType;

        switch (alert.getEventType()) {
            case FALL_DETECTED -> {
                notificationType = NotificationType.FALL_ALERT;
                title = "Cảnh báo phát hiện té ngã";
                body = "Thiết bị phát hiện người đeo có thể đã té ngã "
                        + "và không nhận được phản hồi.";
            }

            case MANUAL_SOS -> {
                notificationType = NotificationType.SOS_ALERT;
                title = "Cảnh báo SOS khẩn cấp";
                body = "Người đeo đã nhấn nút SOS và cần được hỗ trợ "
                        + "ngay lập tức.";
            }

            default -> throw new BusinessException(
                    WearableErrorCode.EMERGENCY_ALERT_PAYLOAD_INVALID
            );
        }

        String deduplicationKey =
                "WEARABLE_EMERGENCY:"
                        + alert.getDevice().getDeviceId()
                        + ":"
                        + alert.getEventId();

        return new CreateNotificationCommand(
                alert.getElderProfile().getId(),
                notificationType,
                NotificationSeverity.CRITICAL,
                NotificationSourceType.EMERGENCY_ALERT,
                alertId,
                deduplicationKey,
                title,
                body,
                buildNotificationData(alert),
                occurredAt
        );
    }

    private Map<String, Object> buildNotificationData(EmergencyAlert alert) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("alertId", alert.getAlertId().toString());
        data.put("eventId", alert.getEventId().toString());
        data.put("deviceId", alert.getDevice().getDeviceId().toString());
        data.put("elderProfileId", alert.getElderProfile().getId().toString());
        data.put("eventType", alert.getEventType().name());
        data.put("reason", alert.getReason());
        data.put("deviceWorn", alert.getDeviceWorn());

        if (alert.getLastHeartRate() != null) {
            data.put("lastHeartRate", alert.getLastHeartRate());
            data.put("lastSpO2", alert.getLastSpO2());
            data.put("healthDataAgeMs", alert.getHealthDataAgeMs());
        }

        if (alert.getPeakAccelerationG() != null) {
            data.put("peakAccelerationG", alert.getPeakAccelerationG());
            data.put("orientationChangeDegrees", alert.getOrientationChangeDegrees());
            data.put("postImpactStillnessMs", alert.getPostImpactStillnessMs());
        }

        return data;
    }
}
