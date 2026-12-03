package com.elca.elcaconnect.wearable.service;

import com.elca.elcaconnect.wearable.dto.request.EmergencyAlertIngestionRequest;
import com.elca.elcaconnect.wearable.dto.response.EmergencyAlertResponse;

public interface EmergencyAlertService {
    EmergencyAlertResponse ingestAlert(EmergencyAlertIngestionRequest request);
}
