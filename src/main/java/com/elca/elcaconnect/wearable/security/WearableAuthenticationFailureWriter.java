package com.elca.elcaconnect.wearable.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WearableAuthenticationFailureWriter {
    ObjectMapper objectMapper;

    public void write(HttpServletResponse response, WearableAuthenticationException exception) throws IOException {
        if (response.isCommitted()) {
            return;
        }

        response.setStatus(exception.getHttpStatus().value());
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> body = new LinkedHashMap<>();

        body.put("success", false);
        body.put("code", exception.getCode());
        body.put("message", exception.getMessage());
        body.put("data", null);
        body.put("errors", new ArrayList<>());
        body.put("timestamp", Instant.now());

        String traceId = MDC.get("traceId");

        body.put("traceId", traceId != null
                        ? traceId
                        : "no-trace");

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
