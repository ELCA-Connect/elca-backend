package com.elca.elcaconnect.wearable.service;

import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertDismissRequest;
import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertIngestionRequest;
import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertResolveRequest;
import com.elca.elcaconnect.wearable.dto.response.EmergencyAlertResponse;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EmergencyAlertService {
    EmergencyAlertResponse ingestAlert(EmergencyAlertIngestionRequest request);

    Page<EmergencyAlertResponse> getAlerts(
            UUID elderProfileId,
            EmergencyAlertStatus status,
            EmergencyAlertType eventType,
            Pageable pageable
    );

    EmergencyAlertResponse getAlertById(UUID elderProfileId, UUID alertId);

    EmergencyAlertResponse acknowledgeAlert(UUID elderProfileId, UUID alertId);

    EmergencyAlertResponse resolveAlert(UUID elderProfileId, UUID alertId, EmergencyAlertResolveRequest request);

    EmergencyAlertResponse dismissAlert(UUID elderProfileId, UUID alertId, EmergencyAlertDismissRequest request);
}
