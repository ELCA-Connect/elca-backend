package com.elca.elcaconnect.wearable.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EmergencyAlertValidationMessage {
    public static final String RESOLUTION_NOTE_TOO_LONG =
            "EMERGENCY_ALERT_RESOLUTION_NOTE_TOO_LONG";

    public static final String DISMISS_REASON_REQUIRED =
            "EMERGENCY_ALERT_DISMISS_REASON_REQUIRED";

    public static final String DISMISS_REASON_TOO_LONG =
            "EMERGENCY_ALERT_DISMISS_REASON_TOO_LONG";
}
