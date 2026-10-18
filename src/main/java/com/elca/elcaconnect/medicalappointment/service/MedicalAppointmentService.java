package com.elca.elcaconnect.medicalappointment.service;

import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCancelRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCreationRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentUpdateRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.MedicalAppointmentResponse;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface MedicalAppointmentService {

    MedicalAppointmentResponse createAppointment(UUID elderProfileId, MedicalAppointmentCreationRequest request);

    MedicalAppointmentResponse getAppointmentById(UUID appointmentId);

    Page<MedicalAppointmentResponse> getAppointments(UUID elderProfileId, MedicalAppointmentStatus status, Instant from,
                                                     Instant to, Pageable pageable);

    MedicalAppointmentResponse updateAppointment(UUID appointmentId, MedicalAppointmentUpdateRequest request);

    MedicalAppointmentResponse completeAppointment(UUID appointmentId);

    MedicalAppointmentResponse cancelAppointment(UUID appointmentId, MedicalAppointmentCancelRequest request);
}
