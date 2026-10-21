package com.elca.elcaconnect.notification.push;

import com.elca.elcaconnect.notification.dto.request.FirebasePushMessage;
import com.elca.elcaconnect.notification.dto.response.FirebasePushResult;

public interface FirebasePushSender {
    FirebasePushResult send(FirebasePushMessage pushMessage);
}
