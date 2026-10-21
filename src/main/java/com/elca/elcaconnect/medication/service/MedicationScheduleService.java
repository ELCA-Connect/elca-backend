package com.elca.elcaconnect.medication.service;

import com.elca.elcaconnect.medication.dto.request.MedicationScheduleCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationScheduleUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationScheduleResponse;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;

import java.util.List;
import java.util.UUID;

public interface MedicationScheduleService {
    MedicationScheduleResponse createMedicationSchedule(UUID medicationId, MedicationScheduleCreationRequest request);

    MedicationScheduleResponse getByMedicationScheduleId(UUID medicationId, UUID scheduleId);

    List<MedicationScheduleResponse> getAllMedicationSchedules(UUID medicationId, MedicationScheduleStatus status);

    MedicationScheduleResponse updateMedicationSchedule(UUID medicationId, UUID scheduleId,
                                                        MedicationScheduleUpdateRequest request);

    void archiveMedicationSchedule(UUID medicationId, UUID scheduleId);

    MedicationScheduleResponse restoreMedicationSchedule(UUID medicationId, UUID scheduleId);
}
