package com.elca.elcaconnect.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.notification.delivery")
public class NotificationDeliveryProperties {
    boolean enabled = false;
    @NotNull
    Duration pollingDelay = Duration.ofSeconds(10);

    @Min(1)
    int batchSize = 100;

    @Min(1)
    int maxAttempts = 5;

    @NotNull
    Duration baseRetryDelay = Duration.ofSeconds(30);

    @NotNull
    Duration maxRetryDelay = Duration.ofMinutes(30);
}
