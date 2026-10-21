package com.elca.elcaconnect.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
@ConfigurationProperties(prefix = "app.appointment.reminder.scheduler")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppointmentReminderSchedulerProperties {
    boolean enabled = false;

    @NotNull
    Duration pollingDelay = Duration.ofSeconds(30);

    @Min(1)
    int batchSize = 100;
}
