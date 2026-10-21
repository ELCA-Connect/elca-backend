package com.elca.elcaconnect.notification.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.notification.dto.request.PushSubscriptionRegisterRequest;
import com.elca.elcaconnect.notification.dto.response.PushSubscriptionResponse;
import com.elca.elcaconnect.notification.entity.PushSubscription;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;
import com.elca.elcaconnect.notification.error.PushSubscriptionErrorCode;
import com.elca.elcaconnect.notification.mapper.PushSubscriptionMapper;
import com.elca.elcaconnect.notification.repository.PushSubscriptionRepository;
import com.elca.elcaconnect.notification.service.PushSubscriptionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PushSubscriptionServiceImpl implements PushSubscriptionService {
    PushSubscriptionRepository subscriptionRepository;
    PushSubscriptionMapper subscriptionMapper;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    @Transactional
    public PushSubscriptionResponse register(PushSubscriptionRegisterRequest request) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        String normalizedInstallationId = request.firebaseInstallationId().strip();
        String normalizedDeviceId = request.deviceId().strip();

        Optional<PushSubscription> deviceSubscription = subscriptionRepository.findByDeviceId(normalizedDeviceId);

        Optional<PushSubscription> installationSubscription = subscriptionRepository
                .findByFirebaseInstallationId(normalizedInstallationId);

        PushSubscription subscription = resolveSubscription(currentUser, deviceSubscription, installationSubscription);

        PushSubscriptionRegisterRequest normalizedRequest = new PushSubscriptionRegisterRequest(
                        normalizedInstallationId,
                        normalizedDeviceId,
                        stripToNull(request.deviceName()),
                        request.platform(),
                        stripToNull(request.appVersion())
                );

        subscriptionMapper.updateEntity(normalizedRequest, subscription);

        subscription.setAppUser(currentUser);
        subscription.setStatus(PushSubscriptionStatus.ACTIVE);
        subscription.setLastSeenAt(Instant.now());

        try {
            PushSubscription savedSubscription = subscriptionRepository.saveAndFlush(subscription);
            return subscriptionMapper.toResponse(savedSubscription);

        } catch (DataIntegrityViolationException exception) {
            throw new BusinessException(PushSubscriptionErrorCode.PUSH_SUBSCRIPTION_CONFLICT);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PushSubscriptionResponse> getMySubscriptions(PushSubscriptionStatus status) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        List<PushSubscription> subscriptions;

        if (status == null) {
            subscriptions = subscriptionRepository
                    .findAllByAppUser_IdOrderByCreatedAtDesc(currentUser.getId());
        } else {
            subscriptions = subscriptionRepository
                    .findAllByAppUser_IdAndStatusOrderByCreatedAtDesc(currentUser.getId(), status);
        }

        return subscriptions.stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void unregister(String deviceId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        String normalizedDeviceId = deviceId.strip();

        Optional<PushSubscription> subscriptionOptional = subscriptionRepository
                .findByAppUser_IdAndDeviceId(currentUser.getId(), normalizedDeviceId);

        if (subscriptionOptional.isEmpty()) {
            return;
        }

        PushSubscription subscription = subscriptionOptional.get();

        if (subscription.getStatus() == PushSubscriptionStatus.INACTIVE) {
            return;
        }

        subscription.setStatus(PushSubscriptionStatus.INACTIVE);
        subscription.setLastSeenAt(Instant.now());
        subscriptionRepository.saveAndFlush(subscription);
    }

    private PushSubscription resolveSubscription(AppUser currentUser, Optional<PushSubscription> deviceSubscription,
                                                 Optional<PushSubscription> installationSubscription) {

        if (deviceSubscription.isPresent() && installationSubscription.isPresent()) {

            PushSubscription deviceOwner = deviceSubscription.get();
            PushSubscription installationOwner = installationSubscription.get();

            boolean sameSubscription = Objects.equals(deviceOwner.getSubscriptionId(),
                    installationOwner.getSubscriptionId());

            if (!sameSubscription) {
                throw new BusinessException(PushSubscriptionErrorCode.PUSH_SUBSCRIPTION_CONFLICT);
            }

            return deviceOwner;
        }

        if (deviceSubscription.isPresent()) {
            return deviceSubscription.get();
        }

        if (installationSubscription.isPresent()) {
            PushSubscription existingInstallation = installationSubscription.get();

            boolean belongsToCurrentUser = Objects.equals(
                    existingInstallation.getAppUser().getId(),
                    currentUser.getId()
            );

            if (!belongsToCurrentUser) {
                throw new BusinessException(PushSubscriptionErrorCode.PUSH_SUBSCRIPTION_CONFLICT);
            }

            return existingInstallation;
        }

        return new PushSubscription();
    }


    private String stripToNull(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.strip();
        return normalized.isEmpty()
                ? null
                : normalized;
    }
}


/*
User A đăng nhập trên điện thoại X
→ token T thuộc User A

User A logout
User B đăng nhập trên điện thoại X
→ Firebase vẫn có thể trả token T
 */