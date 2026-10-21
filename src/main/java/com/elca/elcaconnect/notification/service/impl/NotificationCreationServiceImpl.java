package com.elca.elcaconnect.notification.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;
import com.elca.elcaconnect.elderprofile.error.ElderErrorCode;
import com.elca.elcaconnect.elderprofile.repository.ElderProfileMemberRepository;
import com.elca.elcaconnect.elderprofile.repository.ElderProfileRepository;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.notification.entity.Notification;
import com.elca.elcaconnect.notification.entity.NotificationDelivery;
import com.elca.elcaconnect.notification.entity.PushSubscription;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryChannel;
import com.elca.elcaconnect.notification.enums.NotificationDeliveryStatus;
import com.elca.elcaconnect.notification.enums.NotificationSourceType;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;
import com.elca.elcaconnect.notification.error.NotificationErrorCode;
import com.elca.elcaconnect.notification.repository.NotificationDeliveryRepository;
import com.elca.elcaconnect.notification.repository.NotificationRepository;
import com.elca.elcaconnect.notification.repository.PushSubscriptionRepository;
import com.elca.elcaconnect.notification.service.NotificationCreationService;
import com.elca.elcaconnect.notification.service.command.CreateNotificationCommand;
import com.elca.elcaconnect.notification.service.command.NotificationCreationResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationCreationServiceImpl implements NotificationCreationService {
    NotificationRepository notificationRepository;
    NotificationDeliveryRepository deliveryRepository;
    PushSubscriptionRepository pushSubscriptionRepository;

    ElderProfileRepository elderProfileRepository;
    ElderProfileMemberRepository memberRepository;


    @Override
    @Transactional
    public NotificationCreationResult createForElder(CreateNotificationCommand command) {
        validateCommand(command);


        ElderProfile elderProfile = elderProfileRepository.findOneById(command.elderProfileId())
                        .orElseThrow(() -> new BusinessException(ElderErrorCode.ELDER_PROFILE_NOT_FOUND));

        String deduplicationKey = command.deduplicationKey().strip();

        Optional<Notification> existingNotification = notificationRepository.findByDeduplicationKey(deduplicationKey);

        if (existingNotification.isPresent()) {
            Notification existing = existingNotification.get();

            long deliveryCount = deliveryRepository
                    .countByNotification_NotificationId(existing.getNotificationId());

            return new NotificationCreationResult(existing.getNotificationId(), false, deliveryCount);
        }

        Instant now = Instant.now();

        Notification notification = buildNotification(elderProfile, command, deduplicationKey, now);
        Notification savedNotification = notificationRepository.saveAndFlush(notification);

        List<AppUser> recipients = findActiveRecipients(elderProfile.getId());

        Set<UUID> recipientIds = recipients.stream()
                .map(AppUser::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Set<UUID> recipientsWithPush = findRecipientsWithActivePush(recipientIds);

        List<NotificationDelivery> deliveries = new ArrayList<>(recipients.size() * 2);

        for (AppUser recipient : recipients) {
            deliveries.add(buildInAppDelivery(savedNotification, recipient, now));

            deliveries.add(buildPushDelivery(savedNotification,
                            recipient,
                            recipientsWithPush.contains(recipient.getId()),
                            now
                    )
            );
        }

        if (!deliveries.isEmpty()) {
            deliveryRepository.saveAll(deliveries);
            deliveryRepository.flush();
        }

        return new NotificationCreationResult(
                savedNotification.getNotificationId(),
                true,
                deliveries.size()
        );
    }

    private Notification buildNotification(ElderProfile elderProfile, CreateNotificationCommand command,
                                           String deduplicationKey, Instant now) {

        Notification notification = new Notification();

        notification.setElderProfile(elderProfile);
        notification.setType(command.type());
        notification.setSeverity(command.severity());
        notification.setSourceType(command.sourceType());
        notification.setSourceId(command.sourceId());
        notification.setDeduplicationKey(deduplicationKey);
        notification.setTitle(command.title().strip());
        notification.setBody(command.body().strip());
        notification.setData(normalizeData(command.data()));
        notification.setOccurredAt(command.occurredAt() != null
                        ? command.occurredAt()
                        : now
        );

        return notification;
    }

    private List<AppUser> findActiveRecipients(UUID elderProfileId) {
        List<ElderProfileMember> members = memberRepository
                .findAllByElderProfileIdAndStatus(elderProfileId, ElderMemberStatus.ACTIVE);

        Map<UUID, AppUser> distinctRecipients =
                members.stream()
                        .map(ElderProfileMember::getAppUser)
                        .filter(user -> user != null && user.isActive())
                        .collect(Collectors.toMap(
                                        AppUser::getId,
                                        Function.identity(),
                                        (existing, ignored) -> existing, LinkedHashMap::new
                                )
                        );

        return List.copyOf(distinctRecipients.values());
    }

    private Set<UUID> findRecipientsWithActivePush(Set<UUID> recipientIds) {
        if (recipientIds.isEmpty()) {
            return Set.of();
        }

        List<PushSubscription> subscriptions = pushSubscriptionRepository
                .findAllByAppUser_IdInAndStatus(recipientIds, PushSubscriptionStatus.ACTIVE);

        return subscriptions.stream()
                .map(PushSubscription::getAppUser)
                .map(AppUser::getId)
                .collect(Collectors.toSet());
    }

    private NotificationDelivery buildInAppDelivery(Notification notification, AppUser recipient, Instant now) {
        NotificationDelivery delivery = new NotificationDelivery();

        delivery.setNotification(notification);
        delivery.setRecipientUser(recipient);
        delivery.setChannel(NotificationDeliveryChannel.IN_APP);
        delivery.setStatus(NotificationDeliveryStatus.SENT);
        delivery.setAttemptCount(0);
        delivery.setNextAttemptAt(null);
        delivery.setSentAt(now);
        delivery.setFailedAt(null);
        delivery.setFailureCode(null);
        delivery.setFailureMessage(null);
        delivery.setReadAt(null);

        return delivery;
    }

    private NotificationDelivery buildPushDelivery(Notification notification, AppUser recipient,
                                                   boolean hasActivePushSubscription, Instant now) {
        NotificationDelivery delivery = new NotificationDelivery();

        delivery.setNotification(notification);
        delivery.setRecipientUser(recipient);
        delivery.setChannel(NotificationDeliveryChannel.PUSH);
        delivery.setAttemptCount(0);
        delivery.setSentAt(null);
        delivery.setFailedAt(null);
        delivery.setReadAt(null);

        if (hasActivePushSubscription) {
            delivery.setStatus(NotificationDeliveryStatus.PENDING);
            delivery.setNextAttemptAt(now);
            delivery.setFailureCode(null);
            delivery.setFailureMessage(null);

        } else {
            delivery.setStatus(NotificationDeliveryStatus.SKIPPED);
            delivery.setNextAttemptAt(null);
            delivery.setFailureCode("NO_ACTIVE_PUSH_SUBSCRIPTION");
            delivery.setFailureMessage("The recipient has no active push installation.");
        }

        return delivery;
    }

    private void validateCommand(CreateNotificationCommand command) {
        if (command == null) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_COMMAND_REQUIRED);
        }

        if (command.elderProfileId() == null) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_ELDER_PROFILE_REQUIRED);
        }

        if (command.type() == null) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_TYPE_REQUIRED);
        }

        if (command.severity() == null) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_SEVERITY_REQUIRED);
        }

        if (command.sourceType() == null) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_SOURCE_TYPE_REQUIRED);
        }

        if (command.sourceType() != NotificationSourceType.SYSTEM && command.sourceId() == null) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_SOURCE_ID_REQUIRED);
        }

        if (isBlank(command.deduplicationKey())) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_DEDUPLICATION_KEY_REQUIRED);
        }

        if (isBlank(command.title())) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_TITLE_REQUIRED);
        }

        if (isBlank(command.body())) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_BODY_REQUIRED);
        }

        boolean invalidLength = command.deduplicationKey().strip().length() > 255
                        || command.title().strip().length() > 200
                        || command.body().strip().length() > 2000;

        if (invalidLength || containsNullData(command.data())) {
            throw new BusinessException(NotificationErrorCode.NOTIFICATION_CONTENT_INVALID);
        }
    }

    private boolean containsNullData(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return false;
        }

        return data.entrySet().stream().anyMatch(entry ->
                        entry.getKey() == null || entry.getValue() == null);
    }

    private Map<String, Object> normalizeData(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return new LinkedHashMap<>();
        }

        return new LinkedHashMap<>(data);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
