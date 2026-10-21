package com.elca.elcaconnect.notification.service;

import com.elca.elcaconnect.notification.dto.request.PushSubscriptionRegisterRequest;
import com.elca.elcaconnect.notification.dto.response.PushSubscriptionResponse;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;

import java.util.List;

public interface PushSubscriptionService {
    PushSubscriptionResponse register(PushSubscriptionRegisterRequest request);

    List<PushSubscriptionResponse> getMySubscriptions(PushSubscriptionStatus status);

    void unregister(String deviceId);
}
