package com.elca.elcaconnect.config;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.notification.error.NotificationErrorCode;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(FirebaseProperties.class)
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.firebase", name = "enabled", havingValue = "true")
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FirebaseConfig {

    FirebaseProperties firebaseProperties;

    @Bean
    public FirebaseApp firebaseApp() {
        validateProperties();

        try {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setProjectId(firebaseProperties.getProjectId().trim())
                    .setCredentials(loadCredentials())
                    .build();

            FirebaseApp firebaseApp = FirebaseApp.getApps().isEmpty()
                    ? FirebaseApp.initializeApp(options)
                    : FirebaseApp.getInstance();

            log.info("Firebase Admin SDK initialized successfully. projectId={}",
                    firebaseProperties.getProjectId());

            return firebaseApp;
        } catch (IOException | IllegalArgumentException exception) {
            log.error("Firebase Admin SDK initialization failed.", exception);
            throw new BusinessException(NotificationErrorCode.FIREBASE_CONFIGURATION_INVALID);
        }
    }

    @Bean
    public FirebaseMessaging firebaseMessaging(FirebaseApp firebaseApp) {
        return FirebaseMessaging.getInstance(firebaseApp);
    }

    private GoogleCredentials loadCredentials() throws IOException {
        String credentialsBase64 = firebaseProperties.getCredentialsBase64();

        if (credentialsBase64 != null && !credentialsBase64.isBlank()) {
            byte[] decodedCredentials = Base64.getDecoder().decode(credentialsBase64.trim());
            return GoogleCredentials.fromStream(new ByteArrayInputStream(decodedCredentials));
        }

        /*
         * Local sẽ đọc file từ biến:
         * GOOGLE_APPLICATION_CREDENTIALS
         */
        return GoogleCredentials.getApplicationDefault();
    }

    private void validateProperties() {
        String projectId = firebaseProperties.getProjectId();

        if (projectId == null || projectId.isBlank()) {
            throw new BusinessException(NotificationErrorCode.FIREBASE_CONFIGURATION_INVALID);
        }
    }
}
