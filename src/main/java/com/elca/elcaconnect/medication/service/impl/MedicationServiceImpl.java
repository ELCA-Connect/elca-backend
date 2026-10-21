package com.elca.elcaconnect.medication.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medication.dto.request.MedicationCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationResponse;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import com.elca.elcaconnect.medication.error.MedicationErrorCode;
import com.elca.elcaconnect.medication.mapper.MedicationMapper;
import com.elca.elcaconnect.medication.entity.Medication;
import com.elca.elcaconnect.medication.repository.MedicationRepository;
import com.elca.elcaconnect.medication.service.MedicationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationServiceImpl implements MedicationService {
    MedicationRepository medicationRepository;
    MedicationMapper medicationMapper;
    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    public MedicationResponse createMedication(UUID elderProfileId, MedicationCreationRequest request) {
        AppUser currentUser = requireCurrentUser();
        ElderProfileMember membership = elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());
        ElderProfile elderProfile = membership.getElderProfile();

        Medication medication = medicationMapper.toEntity(request);
        medication.setElderProfile(elderProfile);
        medication.setCreatedBy(currentUser);
        medication.setStatus(MedicationStatus.ACTIVE);
        medication.setArchivedAt(null);

        normalizeMedication(medication);
        validateStrengthPair(medication.getStrengthValue(), medication.getStrengthUnit());

        Medication savedMedication = medicationRepository.saveAndFlush(medication);
        return medicationMapper.toResponse(savedMedication);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicationResponse getMedicationById(UUID elderProfileId, UUID medicationId) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());

        Medication medication = requireMedication(elderProfileId, medicationId);
        return medicationMapper.toResponse(medication);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicationResponse> getAllMedications(UUID elderProfileId, MedicationStatus status, Pageable pageable) {
        AppUser currentUser = requireCurrentUser();

        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());

        return medicationRepository.findAllByElderProfileAndOptionalStatus(elderProfileId, status, pageable)
                .map(medicationMapper::toResponse);
    }

    @Override
    public MedicationResponse updateMedication(UUID elderProfileId, UUID medicationId, MedicationUpdateRequest request) {
        validateUpdateRequest(request);
        AppUser currentUser = requireCurrentUser();

        elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());

        Medication medication = requireMedication(elderProfileId, medicationId);

        if (medication.getStatus() == MedicationStatus.ARCHIVED) {
            throw new BusinessException(MedicationErrorCode.MEDICATION_ARCHIVED);
        }

        validateWritableStatus(request.status());

        medicationMapper.updateEntity(request, medication);
        normalizeMedication(medication);
        validateStrengthPair(medication.getStrengthValue(), medication.getStrengthUnit());

        Medication savedMedication = medicationRepository.save(medication);
        return medicationMapper.toResponse(savedMedication);
    }

    @Override
    public void archiveMedication(UUID elderProfileId, UUID medicationId) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());

        Medication medication = requireMedication(elderProfileId, medicationId);

        if (medication.getStatus() == MedicationStatus.ARCHIVED) {
            return;
        }

        medication.setStatus(MedicationStatus.ARCHIVED);
        medication.setArchivedAt(Instant.now());
        medicationRepository.save(medication);
    }

    @Override
    public MedicationResponse restoreMedication(UUID elderProfileId, UUID medicationId) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());

        Medication medication = requireMedication(elderProfileId, medicationId);

        if (medication.getStatus() != MedicationStatus.ARCHIVED) {
            throw new BusinessException(MedicationErrorCode.MEDICATION_NOT_ARCHIVED);
        }

        medication.setStatus(MedicationStatus.INACTIVE);
        medication.setArchivedAt(null);

        Medication savedMedication = medicationRepository.save(medication);
        return medicationMapper.toResponse(savedMedication);
    }

    private AppUser requireCurrentUser() {
        return currentAppUserProvider.requireCurrentAppUser();
    }

    private Medication requireMedication(UUID elderProfileId, UUID medicationId) {
        return medicationRepository.findByMedicationIdAndElderProfile_Id(medicationId, elderProfileId)
                .orElseThrow(() -> new BusinessException(MedicationErrorCode.MEDICATION_NOT_FOUND));
    }

    private void validateWritableStatus(MedicationStatus status) {
        if (status == MedicationStatus.ARCHIVED) {
            throw new BusinessException(MedicationErrorCode.MEDICATION_STATUS_CHANGE_NOT_ALLOWED);
        }
    }

    private void validateStrengthPair(BigDecimal strengthValue, String strengthUnit) {
        boolean hasStrengthValue = strengthValue != null;

        boolean hasStrengthUnit = strengthUnit != null && !strengthUnit.isBlank();

        if (hasStrengthValue && !hasStrengthUnit) {
            throw new BusinessException(MedicationErrorCode.MEDICATION_STRENGTH_UNIT_REQUIRED);
        }

        if (!hasStrengthValue && hasStrengthUnit) {
            throw new BusinessException(MedicationErrorCode.MEDICATION_STRENGTH_VALUE_REQUIRED);
        }
    }

    private void validateUpdateRequest(MedicationUpdateRequest request) {
        boolean emptyRequest = request.name() == null
                        && request.strengthValue() == null
                        && request.strengthUnit() == null
                        && request.form() == null
                        && request.purpose() == null
                        && request.instructions() == null
                        && request.prescribedBy() == null
                        && request.notes() == null
                        && request.status() == null;

        if (emptyRequest) {
            throw new BusinessException(MedicationErrorCode.MEDICATION_UPDATE_EMPTY);
        }
    }

    private void normalizeMedication(Medication medication) {
        medication.setName(medication.getName().strip());

        medication.setStrengthUnit(stripToNull(medication.getStrengthUnit()));

        medication.setForm(stripToNull(medication.getForm()));

        medication.setPurpose(stripToNull(medication.getPurpose()));

        medication.setInstructions(stripToNull(medication.getInstructions()));

        medication.setPrescribedBy(stripToNull(medication.getPrescribedBy()));

        medication.setNotes(stripToNull(medication.getNotes()));
    }

    private String stripToNull(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.strip();

        return normalized.isEmpty()
                ? null
                : normalized;
    }
}
