package com.elca.elcaconnect.notification.scheduler;

import com.elca.elcaconnect.notification.enums.NotificationDeliveryProcessOutcome;
import com.elca.elcaconnect.notification.service.NotificationDeliveryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.experimental.FieldDefaults;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@ConditionalOnProperty(prefix = "app.notification.delivery", name = "enabled", havingValue = "true")
public class NotificationDeliveryScheduler {

    NotificationDeliveryService notificationDeliveryService;

    @Scheduled(fixedDelayString = "${app.notification.delivery.polling-delay:PT10S}")
    @SchedulerLock(
            name = "notificationDeliveryScheduler",
            lockAtMostFor = "PT4M",
            lockAtLeastFor = "PT1S"
    )
    public void deliverPendingNotifications() {
        List<UUID> deliveryIds = notificationDeliveryService.findDueDeliveryIds();

        if (deliveryIds.isEmpty()) {
            return;
        }

        Map<NotificationDeliveryProcessOutcome, Integer> outcomeCounts =
                new EnumMap<>(NotificationDeliveryProcessOutcome.class);

        for (UUID deliveryId : deliveryIds) {
            try {
                NotificationDeliveryProcessOutcome outcome = notificationDeliveryService.processDelivery(deliveryId);
                outcomeCounts.merge(outcome, 1, Integer::sum);

            } catch (RuntimeException exception) {
                log.error("Notification delivery processing failed unexpectedly. deliveryId={}", deliveryId, exception);
                outcomeCounts.merge(NotificationDeliveryProcessOutcome.FAILED, 1, Integer::sum);
            }
        }

        log.info("Notification delivery job completed. requested={}, outcomes={}", deliveryIds.size(), outcomeCounts);
    }
}
