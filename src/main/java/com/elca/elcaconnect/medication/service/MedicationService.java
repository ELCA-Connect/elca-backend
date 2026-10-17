package com.elca.elcaconnect.medication.service;

import com.elca.elcaconnect.medication.dto.request.MedicationCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationResponse;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface MedicationService {
    MedicationResponse createMedication(UUID elderProfileId, MedicationCreationRequest request);

    MedicationResponse getMedicationById(UUID elderProfileId, UUID medicationId);

    Page<MedicationResponse> getAllMedications(UUID elderProfileId, MedicationStatus status, Pageable pageable);

    MedicationResponse updateMedication(UUID elderProfileId, UUID medicationId, MedicationUpdateRequest request);

    void archiveMedication(UUID elderProfileId, UUID medicationId);

    MedicationResponse restoreMedication(UUID elderProfileId, UUID medicationId);
}
