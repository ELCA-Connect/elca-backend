package com.elca.elcaconnect.aichat.config;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.ai.provider.groq")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroqProperties {
    String baseUrl = "https://api.groq.com/openai/v1";

    String apiKey;

    String model = "qwen/qwen3.8-27b";

    Double temperature = 0.4;

    Double topP = 0.8;

    Integer maxCompletionTokens = 2048;

    String reasoningEffort = "none";

    Duration connectTimeout = Duration.ofSeconds(10);

    Duration readTimeout = Duration.ofSeconds(90);
}
