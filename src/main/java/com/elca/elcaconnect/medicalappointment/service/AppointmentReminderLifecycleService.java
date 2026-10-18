package com.elca.elcaconnect.medicalappointment.service;

import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;

public interface AppointmentReminderLifecycleService {
    /**
     * Tính lại remindAt khi appointmentAt thay đổi.
     */
    void rescheduleReminders(MedicalAppointment appointment);

    /**
     * Hủy toàn bộ reminder PENDING khi appointment
     * hoàn thành hoặc bị hủy.
     */
    void cancelPendingReminders(MedicalAppointment appointment);
}
