package com.elca.elcaconnect.notification.push;

import com.elca.elcaconnect.notification.dto.request.FirebasePushMessage;
import com.elca.elcaconnect.notification.dto.response.FirebasePushResult;
import com.elca.elcaconnect.notification.push.impl.FirebasePushSenderImpl;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FirebasePushSenderImplTest {
    @Mock
    FirebaseMessaging firebaseMessaging;

    FirebasePushSenderImpl firebasePushSender;

    @BeforeEach
    void setUp() {
        firebasePushSender = new FirebasePushSenderImpl(firebaseMessaging);
    }

    @Test
    void shouldSendPushNotificationSuccessfully() throws Exception {

        when(firebaseMessaging.send(any(Message.class)))
                .thenReturn("projects/elca/messages/test-message-id");

        FirebasePushMessage pushMessage =
                new FirebasePushMessage(
                        "test-firebase-installation-id",
                        "Medication reminder",
                        "It is time to take your medication.",
                        Map.of(
                                "notificationId",
                                "123",
                                "type",
                                "MEDICATION_REMINDER"
                        )
                );

        FirebasePushResult result = firebasePushSender.send(pushMessage);

        assertThat(result.success()).isTrue();
        assertThat(result.providerMessageId()).isEqualTo("projects/elca/messages/test-message-id");

        assertThat(result.errorCode()).isNull();
        assertThat(result.errorMessage()).isNull();
        assertThat(result.invalidInstallation()).isFalse();

        verify(firebaseMessaging).send(any(Message.class));
    }

    @Test
    void shouldRejectMissingInstallationId() {
        FirebasePushMessage pushMessage =
                new FirebasePushMessage(
                        " ",
                        "Medication reminder",
                        "It is time to take your medication.",
                        Map.of()
                );

        FirebasePushResult result = firebasePushSender.send(pushMessage);

        assertThat(result.success()).isFalse();

        assertThat(result.errorCode())
                .isEqualTo("INVALID_PUSH_MESSAGE");

        assertThat(result.invalidInstallation())
                .isFalse();
    }

    @Test
    void shouldRejectNullDataValue() {
        FirebasePushMessage pushMessage = new FirebasePushMessage(
                        "test-firebase-installation-id",
                        "Appointment reminder",
                        "Your appointment is coming up.",
                        new java.util.HashMap<>()
                );

        pushMessage.data().put("appointmentId", null);

        FirebasePushResult result = firebasePushSender.send(pushMessage);

        assertThat(result.success()).isFalse();
        assertThat(result.errorCode()).isEqualTo("INVALID_PUSH_MESSAGE");
    }
}
