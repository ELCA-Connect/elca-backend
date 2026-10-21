package com.elca.elcaconnect.config;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.medication.scheduler")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MedicationSchedulerProperties {
    boolean enabled = true;

    /*
     * Sinh intake cho 24 giờ trước đó.
     * Giúp backfill nếu server từng bị ngừng.
     */
    Duration lookBack = Duration.ofHours(24);

    /*
     * Sinh intake trước 24 giờ.
     * Đủ để app hiển thị lịch sắp tới và gửi notification.
     */
    Duration lookAhead = Duration.ofHours(24);

    /*
     * Sau 2 giờ kể từ scheduledAt mà vẫn PENDING
     * thì chuyển thành MISSED.
     */
    Duration missedAfter = Duration.ofHours(2);

    int batchSize = 200;
}
