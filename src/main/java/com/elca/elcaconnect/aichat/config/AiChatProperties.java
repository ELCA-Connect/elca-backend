package com.elca.elcaconnect.aichat.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Component
@Validated
@ConfigurationProperties(prefix = "app.ai.chat")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiChatProperties {
    @Min(2)
    @Max(100)
    int maxHistoryMessages = 20;

}
