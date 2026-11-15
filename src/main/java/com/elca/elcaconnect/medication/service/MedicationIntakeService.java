package com.elca.elcaconnect.medication.service;

import com.elca.elcaconnect.medication.dto.request.MedicationMarkTakenRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationSkipIntakeRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationIntakeResponse;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface MedicationIntakeService {
    MedicationIntakeResponse getIntakeById(UUID intakeId);

    Page<MedicationIntakeResponse> getAllIntakesByMedication(UUID medicationId, MedicationIntakeStatus status, Pageable pageable);

    MedicationIntakeResponse markIntakeTaken(UUID intakeId, MedicationMarkTakenRequest request);

    MedicationIntakeResponse skipIntake(UUID intakeId, MedicationSkipIntakeRequest request);

    Page<MedicationIntakeResponse> getIntakesByElderProfile(UUID elderProfileId, Instant from, Instant to,
                                                            MedicationIntakeStatus status, Pageable pageable);
}
