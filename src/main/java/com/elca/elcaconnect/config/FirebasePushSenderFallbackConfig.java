package com.elca.elcaconnect.config;

import com.elca.elcaconnect.notification.dto.response.FirebasePushResult;
import com.elca.elcaconnect.notification.push.FirebasePushSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class FirebasePushSenderFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(FirebasePushSender.class)
    FirebasePushSender disabledFirebasePushSender() {
        return pushMessage -> FirebasePushResult.failure(
                        "FIREBASE_DISABLED",
                        "Firebase push delivery is disabled.",
                        false
                );
    }
}
