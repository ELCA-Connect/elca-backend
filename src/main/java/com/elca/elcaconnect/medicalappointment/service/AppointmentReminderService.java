package com.elca.elcaconnect.medicalappointment.service;

import com.elca.elcaconnect.medicalappointment.dto.request.AppointmentReminderReplaceRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.AppointmentReminderResponse;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;

import java.util.List;
import java.util.UUID;

public interface AppointmentReminderService {
    List<AppointmentReminderResponse> getReminders(UUID appointmentId, AppointmentReminderStatus status);

    List<AppointmentReminderResponse> replaceReminders(UUID appointmentId, AppointmentReminderReplaceRequest request);

    void cancelPendingReminders(UUID appointmentId);
}
