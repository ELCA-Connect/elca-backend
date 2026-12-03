package com.elca.elcaconnect.wearable.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.wearable.dto.request.WearableDeviceRegistrationRequest;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceRegistrationResponse;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceResponse;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import com.elca.elcaconnect.wearable.service.WearableDeviceService;

import java.util.List;
import java.util.UUID;

import com.elca.elcaconnect.wearable.dto.request.WearableDeviceRegistrationRequest;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceRegistrationResponse;
import com.elca.elcaconnect.wearable.dto.response.WearableDeviceResponse;
import com.elca.elcaconnect.wearable.entity.WearableDevice;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import com.elca.elcaconnect.wearable.error.WearableErrorCode;
import com.elca.elcaconnect.wearable.mapper.WearableDeviceMapper;
import com.elca.elcaconnect.wearable.repository.WearableDeviceRepository;
import com.elca.elcaconnect.wearable.security.WearableCredentialManager;
import com.elca.elcaconnect.wearable.service.WearableDeviceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WearableDeviceServiceImpl implements WearableDeviceService {
    WearableDeviceRepository deviceRepository;
    WearableDeviceMapper deviceMapper;
    WearableCredentialManager credentialManager;

    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    @Transactional
    public WearableDeviceRegistrationResponse registerDevice(UUID elderProfileId, WearableDeviceRegistrationRequest request) {
        AppUser currentUser = requireCurrentUser();
        ElderProfileMember membership = elderProfileAccessService.requireOwnerAccess(elderProfileId, currentUser.getId());
        ElderProfile elderProfile = membership.getElderProfile();
        String normalizedHardwareUid = normalizeHardwareUid(request.hardwareUid());

        if (deviceRepository.existsByHardwareUid(normalizedHardwareUid)) {
            throw new BusinessException(WearableErrorCode.WEARABLE_HARDWARE_UID_CONFLICT);
        }

        String rawSecret = credentialManager.generateSecret();
        String credentialHash = credentialManager.hashSecret(rawSecret);

        WearableDevice device = WearableDevice.builder()
                        .elderProfile(elderProfile)
                        .hardwareUid(normalizedHardwareUid)
                        .displayName(request.displayName().strip())
                        .firmwareVersion(stripToNull(request.firmwareVersion()))
                        .credentialHash(credentialHash)
                        .credentialVersion(1)
                        .status(WearableDeviceStatus.PENDING_ACTIVATION)
                        .build();

        try {
            WearableDevice savedDevice = deviceRepository.saveAndFlush(device);
            String deviceToken = credentialManager.buildDeviceToken(savedDevice.getDeviceId(), rawSecret);
            return deviceMapper.toRegistrationResponse(savedDevice, deviceToken);

        } catch (DataIntegrityViolationException exception) {
            throw new BusinessException(WearableErrorCode.WEARABLE_HARDWARE_UID_CONFLICT);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<WearableDeviceResponse> getDevices(UUID elderProfileId, WearableDeviceStatus status) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());
        List<WearableDevice> devices;

        if (status == null) {
            devices = deviceRepository.findAllByElderProfile_IdOrderByCreatedAtDesc(elderProfileId);
        } else {
            devices = deviceRepository
                    .findAllByElderProfile_IdAndStatusOrderByCreatedAtDesc(elderProfileId, status);
        }

        return devices.stream()
                .map(deviceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WearableDeviceResponse getDevice(UUID elderProfileId, UUID deviceId) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());
        WearableDevice device = requireDevice(elderProfileId, deviceId);

        return deviceMapper.toResponse(device);
    }

    @Override
    @Transactional
    public WearableDeviceResponse deactivateDevice(UUID elderProfileId, UUID deviceId) {
        AppUser currentUser = requireCurrentUser();

        elderProfileAccessService.requireOwnerAccess(elderProfileId, currentUser.getId());
        WearableDevice device = requireDevice(elderProfileId, deviceId);

        validateNotRevoked(device);

        if (device.getStatus() == WearableDeviceStatus.INACTIVE) {
            return deviceMapper.toResponse(device);
        }

        device.setStatus(WearableDeviceStatus.INACTIVE);
        WearableDevice savedDevice = deviceRepository.saveAndFlush(device);
        return deviceMapper.toResponse(savedDevice);
    }

    @Override
    @Transactional
    public WearableDeviceRegistrationResponse rotateCredential(UUID elderProfileId, UUID deviceId) {
        AppUser currentUser = requireCurrentUser();

        elderProfileAccessService.requireOwnerAccess(elderProfileId, currentUser.getId());
        WearableDevice device = requireDevice(elderProfileId, deviceId);

        validateNotRevoked(device);
        String newRawSecret = credentialManager.generateSecret();
        device.setCredentialHash(credentialManager.hashSecret(newRawSecret));
        device.setCredentialVersion(device.getCredentialVersion() + 1);
        device.setStatus(WearableDeviceStatus.PENDING_ACTIVATION);
        device.setActivatedAt(null);

        WearableDevice savedDevice = deviceRepository.saveAndFlush(device);
        String newDeviceToken = credentialManager.buildDeviceToken(savedDevice.getDeviceId(), newRawSecret);
        return deviceMapper.toRegistrationResponse(savedDevice, newDeviceToken);
    }

    @Override
    @Transactional
    public WearableDeviceResponse revokeDevice(UUID elderProfileId, UUID deviceId) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireOwnerAccess(elderProfileId, currentUser.getId());
        WearableDevice device = requireDevice(elderProfileId, deviceId);

        if (device.getStatus() == WearableDeviceStatus.REVOKED) {
            return deviceMapper.toResponse(device);
        }

        String discardedSecret = credentialManager.generateSecret();

        device.setCredentialHash(credentialManager.hashSecret(discardedSecret));
        device.setCredentialVersion(device.getCredentialVersion() + 1);
        device.setStatus(WearableDeviceStatus.REVOKED);
        device.setRevokedAt(Instant.now());

        WearableDevice savedDevice = deviceRepository.saveAndFlush(device);
        return deviceMapper.toResponse(savedDevice);
    }

    private WearableDevice requireDevice(UUID elderProfileId, UUID deviceId) {
        return deviceRepository.findByDeviceIdAndElderProfile_Id(deviceId, elderProfileId)
                .orElseThrow(() -> new BusinessException(WearableErrorCode.WEARABLE_DEVICE_NOT_FOUND));
    }

    private AppUser requireCurrentUser() {
        return currentAppUserProvider.requireCurrentAppUser();
    }

    private void validateNotRevoked(WearableDevice device) {
        if (device.getStatus() == WearableDeviceStatus.REVOKED) {
            throw new BusinessException(WearableErrorCode.WEARABLE_STATUS_CHANGE_NOT_ALLOWED);
        }
    }

    private String normalizeHardwareUid(String hardwareUid) {
        String normalized = hardwareUid
                .replace(":", "")
                .replace("-", "")
                .strip()
                .toUpperCase(Locale.ROOT);

        if (!normalized.matches("^[0-9A-F]{12,64}$")) {
            throw new BusinessException(WearableErrorCode.WEARABLE_HARDWARE_UID_INVALID);
        }

        return normalized;
    }

    private String stripToNull(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.strip();
        return normalized.isEmpty() ? null : normalized;
    }
}
