package com.elca.elcaconnect.aichat.prompt;

import lombok.Getter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Getter
@Component
public class SystemPrompt {
    private static final String PROMPT_PATH = "prompts/system-prompt.txt";
    private final String content;
    private final String version;

    public SystemPrompt() {
        this.content = loadPrompt();
        this.version = calculateVersion(content);
    }

    private String loadPrompt() {
        ClassPathResource resource = new ClassPathResource(PROMPT_PATH);

        try {
            String prompt = resource.getContentAsString(StandardCharsets.UTF_8);

            if (prompt == null || prompt.isBlank()) {
                throw new IllegalStateException("AI system prompt must not be empty");
            }

            return prompt.strip();

        } catch (IOException exception) {
            throw new IllegalStateException("Could not load AI system prompt", exception);
        }
    }

    private String calculateVersion(String prompt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(prompt.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of()
                    .formatHex(hash)
                    .substring(0, 16);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available", exception);
        }
    }
}
