package com.elca.elcaconnect.notification.service.impl;

import com.elca.elcaconnect.config.NotificationDeliveryProperties;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.notification.dto.request.FirebasePushMessage;
import com.elca.elcaconnect.notification.dto.response.FirebasePushResult;
import com.elca.elcaconnect.notification.entity.Notification;
import com.elca.elcaconnect.notification.entity.NotificationDelivery;
import com.elca.elcaconnect.notification.entity.PushSubscription;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryChannel;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryProcessOutcome;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryStatus;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;
import com.elca.elcaconnect.notification.push.FirebasePushSender;
import com.elca.elcaconnect.notification.repository.NotificationDeliveryRepository;
import com.elca.elcaconnect.notification.repository.PushSubscriptionRepository;
import com.elca.elcaconnect.notification.service.NotificationDeliveryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationDeliveryServiceImpl implements NotificationDeliveryService {
    private static final Set<String> RETRYABLE_FIREBASE_ERRORS = Set.of(
            "UNAVAILABLE",
            "INTERNAL",
            "QUOTA_EXCEEDED",
            "UNKNOWN_FIREBASE_ERROR",
            "PUSH_SENDER_EXCEPTION"
    );

    NotificationDeliveryRepository deliveryRepository;
    PushSubscriptionRepository pushSubscriptionRepository;
    FirebasePushSender firebasePushSender;
    NotificationDeliveryProperties properties;

    @Override
    @Transactional(readOnly = true)
    public List<UUID> findDueDeliveryIds() {
        int batchSize = Math.max(1, properties.getBatchSize());

        Slice<NotificationDelivery> deliverySlice = deliveryRepository
                .findAllByChannelAndStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
                                NotificationDeliveryChannel.PUSH,
                                NotificationDeliveryStatus.PENDING,
                                Instant.now(),
                                PageRequest.of(0, batchSize)
                        );

        return deliverySlice.getContent()
                .stream()
                .map(NotificationDelivery::getDeliveryId)
                .toList();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDeliveryProcessOutcome processDelivery(UUID deliveryId) {
        NotificationDelivery delivery = deliveryRepository
                .findByDeliveryId(deliveryId)
                .orElse(null);

        if (!isProcessable(delivery)) {
            return NotificationDeliveryProcessOutcome.IGNORED;
        }

        Instant now = Instant.now();
        int attemptCount = calculateNextAttemptCount(delivery);

        delivery.setAttemptCount(attemptCount);
        AppUser recipient = delivery.getRecipientUser();

        List<PushSubscription> subscriptions = pushSubscriptionRepository
                .findAllByAppUser_IdAndStatus(recipient.getId(), PushSubscriptionStatus.ACTIVE);

        if (subscriptions.isEmpty()) {
            markSkipped(delivery, attemptCount, now);
            deliveryRepository.saveAndFlush(delivery);
            return NotificationDeliveryProcessOutcome.SKIPPED;
        }

        Notification notification = delivery.getNotification();
        Map<String, String> pushData = buildPushData(notification);
        List<FirebasePushResult> results = new ArrayList<>();
        List<PushSubscription> invalidSubscriptions = new ArrayList<>();

        for (PushSubscription subscription : subscriptions) {

            FirebasePushMessage pushMessage = new FirebasePushMessage(
                            subscription.getFirebaseInstallationId(),
                            notification.getTitle(),
                            notification.getBody(),
                            pushData
                    );

            FirebasePushResult result;

            try {
                result = firebasePushSender.send(pushMessage);

            } catch (RuntimeException exception) {
                log.error("Unexpected push sender error. deliveryId={}, subscriptionId={}",
                        deliveryId,
                        subscription.getSubscriptionId(),
                        exception
                );

                result = FirebasePushResult.failure(
                        "PUSH_SENDER_EXCEPTION",
                        "An unexpected push sender error occurred.",
                        false
                );
            }

            results.add(result);

            if (result.invalidInstallation()) {
                subscription.setStatus(PushSubscriptionStatus.INACTIVE);
                invalidSubscriptions.add(subscription);
            }
        }

        if (!invalidSubscriptions.isEmpty()) {
            pushSubscriptionRepository.saveAll(invalidSubscriptions);
        }

        boolean atLeastOneSuccess = results.stream().anyMatch(FirebasePushResult::success);

        if (atLeastOneSuccess) {
            markSent(delivery, attemptCount, now);
            deliveryRepository.saveAndFlush(delivery);
            return NotificationDeliveryProcessOutcome.SENT;
        }

        FirebasePushResult primaryFailure = findPrimaryFailure(results);

        boolean hasRetryableFailure = results.stream()
                        .filter(result -> !result.success())
                        .map(FirebasePushResult::errorCode)
                        .anyMatch(this::isRetryableError);

        if (hasRetryableFailure && attemptCount < properties.getMaxAttempts()) {
            scheduleRetry(delivery, attemptCount, primaryFailure, now);
            deliveryRepository.saveAndFlush(delivery);
            return NotificationDeliveryProcessOutcome.RETRY_SCHEDULED;
        }

        markFailed(delivery, attemptCount, primaryFailure, now);
        deliveryRepository.saveAndFlush(delivery);
        return NotificationDeliveryProcessOutcome.FAILED;
    }

    private boolean isProcessable(NotificationDelivery delivery) {
        if (delivery == null) {
            return false;
        }

        if (delivery.getChannel() != NotificationDeliveryChannel.PUSH) {
            return false;
        }

        if (delivery.getStatus() != NotificationDeliveryStatus.PENDING) {
            return false;
        }

        Instant nextAttemptAt = delivery.getNextAttemptAt();
        return nextAttemptAt != null && !nextAttemptAt.isAfter(Instant.now());
    }

    private int calculateNextAttemptCount(NotificationDelivery delivery) {
        Integer currentAttempt = delivery.getAttemptCount();
        return currentAttempt == null
                ? 1
                : currentAttempt + 1;
    }

    private Map<String, String> buildPushData(
            Notification notification) {
        Map<String, String> pushData = new LinkedHashMap<>();
        Map<String, Object> notificationData = notification.getData();

        if (notificationData != null) {
            notificationData.forEach(
                    (key, value) -> {
                        if (key != null && value != null) {
                            pushData.put(key, String.valueOf(value));
                        }
                    }
            );
        }

        pushData.put("notificationId", notification.getNotificationId().toString());
        pushData.put("notificationType", notification.getType().name());
        pushData.put("sourceType", notification.getSourceType().name());

        if (notification.getSourceId() != null) {
            pushData.put("sourceId", notification.getSourceId().toString());
        }

        if (notification.getElderProfile() != null) {
            pushData.put("elderProfileId", notification.getElderProfile().getId().toString());
        }

        return pushData;
    }

    private FirebasePushResult findPrimaryFailure(List<FirebasePushResult> results) {
        return results.stream()
                .filter(result -> !result.success())
                .findFirst()
                .orElseGet(() ->
                        FirebasePushResult.failure(
                                "UNKNOWN_FIREBASE_ERROR",
                                "Firebase push delivery failed.",
                                false
                        )
                );
    }

    private boolean isRetryableError(String errorCode) {
        return errorCode != null && RETRYABLE_FIREBASE_ERRORS.contains(errorCode);
    }

    private void markSent(NotificationDelivery delivery, int attemptCount, Instant sentAt) {
        delivery.setStatus(NotificationDeliveryStatus.SENT);
        delivery.setAttemptCount(attemptCount);
        delivery.setNextAttemptAt(null);
        delivery.setSentAt(sentAt);
        delivery.setFailedAt(null);
        delivery.setFailureCode(null);
        delivery.setFailureMessage(null);
    }

    private void markSkipped(NotificationDelivery delivery, int attemptCount, Instant currentTime) {
        delivery.setStatus(NotificationDeliveryStatus.SKIPPED);
        delivery.setAttemptCount(attemptCount);
        delivery.setNextAttemptAt(null);
        delivery.setSentAt(null);
        delivery.setFailedAt(null);
        delivery.setFailureCode("NO_ACTIVE_PUSH_SUBSCRIPTION");
        delivery.setFailureMessage("The recipient has no active push installation.");
    }

    private void scheduleRetry(NotificationDelivery delivery, int attemptCount, FirebasePushResult failure,
                               Instant currentTime) {
        Duration retryDelay = calculateRetryDelay(attemptCount);

        delivery.setStatus(NotificationDeliveryStatus.PENDING);
        delivery.setAttemptCount(attemptCount);
        delivery.setNextAttemptAt(currentTime.plus(retryDelay));
        delivery.setSentAt(null);
        delivery.setFailedAt(null);
        delivery.setFailureCode(normalizeErrorCode(failure.errorCode()));
        delivery.setFailureMessage(normalizeErrorMessage(failure.errorMessage()));
    }

    private void markFailed(NotificationDelivery delivery, int attemptCount, FirebasePushResult failure,
                            Instant failedAt) {

        delivery.setStatus(NotificationDeliveryStatus.FAILED);
        delivery.setAttemptCount(attemptCount);
        delivery.setNextAttemptAt(null);
        delivery.setSentAt(null);
        delivery.setFailedAt(failedAt);
        delivery.setFailureCode(normalizeErrorCode(failure.errorCode()));
        delivery.setFailureMessage(normalizeErrorMessage(failure.errorMessage()));
    }

    private Duration calculateRetryDelay(int attemptCount) {
        Duration baseDelay = properties.getBaseRetryDelay();
        Duration maxDelay = properties.getMaxRetryDelay();

        int exponent = Math.min(Math.max(attemptCount - 1, 0), 10);

        long multiplier = 1L << exponent;
        Duration calculatedDelay = baseDelay.multipliedBy(multiplier);

        if (calculatedDelay.compareTo(maxDelay) > 0) {
            return maxDelay;
        }

        return calculatedDelay;
    }

    private String normalizeErrorCode(String errorCode) {
        if (errorCode == null || errorCode.isBlank()) {
            return "UNKNOWN_FIREBASE_ERROR";
        }

        String normalized = errorCode.strip();

        return normalized.length() <= 100
                ? normalized
                : normalized.substring(0, 100);
    }

    private String normalizeErrorMessage(String errorMessage) {
        if (errorMessage == null || errorMessage.isBlank()) {
            return "Firebase push delivery failed.";
        }

        String normalized = errorMessage.strip();

        return normalized.length() <= 1000
                ? normalized
                : normalized.substring(0, 1000);
    }
}
