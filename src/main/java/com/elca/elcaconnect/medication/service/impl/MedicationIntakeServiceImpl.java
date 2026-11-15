package com.elca.elcaconnect.medication.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medication.dto.request.MedicationMarkTakenRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationSkipIntakeRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationIntakeResponse;
import com.elca.elcaconnect.medication.enums.MedicationIntakeResolutionSource;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.error.MedicationErrorCode;
import com.elca.elcaconnect.medication.error.MedicationIntakeErrorCode;
import com.elca.elcaconnect.medication.mapper.MedicationIntakeMapper;
import com.elca.elcaconnect.medication.entity.Medication;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import com.elca.elcaconnect.medication.repository.MedicationIntakeRepository;
import com.elca.elcaconnect.medication.repository.MedicationRepository;
import com.elca.elcaconnect.medication.service.MedicationIntakeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeServiceImpl implements MedicationIntakeService {
    MedicationIntakeRepository medicationIntakeRepository;
    MedicationRepository medicationRepository;
    MedicationIntakeMapper medicationIntakeMapper;

    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;

    private static final Duration MAX_INTAKE_QUERY_RANGE = Duration.ofDays(31);

    @Override
    @Transactional(readOnly = true)
    public MedicationIntakeResponse getIntakeById(UUID intakeId) {
        AppUser currentUser = requireCurrentUser();
        MedicationIntake intake = requireIntake(intakeId);
        requireViewAccess(intake, currentUser);
        return medicationIntakeMapper.toResponse(intake);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicationIntakeResponse> getAllIntakesByMedication(UUID medicationId, MedicationIntakeStatus status, Pageable pageable) {
        AppUser currentUser = requireCurrentUser();
        Medication medication = requireMedication(medicationId);

        elderProfileAccessService.requireViewAccess(medication.getElderProfile().getId(), currentUser.getId());
        Page<MedicationIntake> intakePage;

        if (status == null) {
            intakePage = medicationIntakeRepository
                    .findAllBySchedule_Medication_MedicationIdOrderByScheduledAtDesc(medicationId, pageable);
        } else {
            intakePage = medicationIntakeRepository
                    .findAllBySchedule_Medication_MedicationIdAndStatusOrderByScheduledAtDesc(medicationId, status, pageable);
        }

        return intakePage.map(medicationIntakeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicationIntakeResponse> getIntakesByElderProfile(UUID elderProfileId, Instant from, Instant to, MedicationIntakeStatus status, Pageable pageable) {
        validateIntakeRange(from, to);
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());

        Page<MedicationIntake> intakePage;

        if (status == null) {
            intakePage = medicationIntakeRepository
                    .findAllBySchedule_Medication_ElderProfile_IdAndScheduledAtGreaterThanEqualAndScheduledAtLessThanOrderByScheduledAtAsc(
                            elderProfileId, from, to, pageable);
        } else {
            intakePage = medicationIntakeRepository
                    .findAllBySchedule_Medication_ElderProfile_IdAndScheduledAtGreaterThanEqualAndScheduledAtLessThanAndStatusOrderByScheduledAtAsc(
                            elderProfileId, from, to, status, pageable);
        }

        return intakePage.map(medicationIntakeMapper::toResponse);
    }

    @Override
    @Transactional
    public MedicationIntakeResponse markIntakeTaken(UUID intakeId, MedicationMarkTakenRequest request) {
        AppUser currentUser = requireCurrentUser();

        MedicationIntake intake = requireIntake(intakeId);
        requireEditAccess(intake, currentUser);
        validateResolvable(intake);

        Instant resolvedAt = Instant.now();
        Instant takenAt = request.takenAt() != null
                ? request.takenAt()
                : resolvedAt;

        validateTakenAt(takenAt, resolvedAt);

        intake.setStatus(MedicationIntakeStatus.TAKEN);
        intake.setTakenAt(takenAt);
        intake.setResolvedAt(resolvedAt);
        intake.setResolvedBy(currentUser);
        intake.setResolutionSource(MedicationIntakeResolutionSource.FAMILY_MEMBER);
        intake.setNotes(stripToNull(request.notes()));

        MedicationIntake savedIntake = medicationIntakeRepository.saveAndFlush(intake);
        return medicationIntakeMapper.toResponse(savedIntake);
    }

    @Override
    @Transactional
    public MedicationIntakeResponse skipIntake(UUID intakeId, MedicationSkipIntakeRequest request) {
        AppUser currentUser = requireCurrentUser();

        MedicationIntake intake = requireIntake(intakeId);

        requireEditAccess(intake, currentUser);
        validateResolvable(intake);
        Instant resolvedAt = Instant.now();

        intake.setStatus(MedicationIntakeStatus.SKIPPED);
        intake.setTakenAt(null);
        intake.setResolvedAt(resolvedAt);
        intake.setResolvedBy(currentUser);
        intake.setResolutionSource(MedicationIntakeResolutionSource.FAMILY_MEMBER);
        intake.setNotes(stripToNull(request.notes()));

        MedicationIntake savedIntake = medicationIntakeRepository.saveAndFlush(intake);
        return medicationIntakeMapper.toResponse(savedIntake);
    }

    private AppUser requireCurrentUser() {
        return currentAppUserProvider.requireCurrentAppUser();
    }

    private MedicationIntake requireIntake(UUID intakeId) {
        return medicationIntakeRepository.findByIntakeId(intakeId)
                .orElseThrow(() -> new BusinessException(MedicationIntakeErrorCode.MEDICATION_INTAKE_NOT_FOUND));
    }

    private Medication requireMedication(UUID medicationId) {
        return medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException(MedicationErrorCode.MEDICATION_NOT_FOUND));
    }

    private void requireViewAccess(MedicationIntake intake, AppUser currentUser) {
        UUID elderProfileId = extractElderProfileId(intake);
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());
    }

    private void requireEditAccess(MedicationIntake intake, AppUser currentUser) {
        UUID elderProfileId = extractElderProfileId(intake);
        elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());
    }

    private UUID extractElderProfileId(MedicationIntake intake) {
        return intake.getSchedule()
                .getMedication()
                .getElderProfile()
                .getId();
    }

    private void validateResolvable(MedicationIntake intake) {
        MedicationIntakeStatus status = intake.getStatus();

        boolean resolvable = status == MedicationIntakeStatus.PENDING
                || status == MedicationIntakeStatus.MISSED;

        if (!resolvable) {
            throw new BusinessException(MedicationIntakeErrorCode.MEDICATION_INTAKE_NOT_RESOLVABLE);
        }
    }

    private void validateTakenAt(Instant takenAt, Instant currentTime) {
        if (takenAt.isAfter(currentTime)) {
            throw new BusinessException(MedicationIntakeErrorCode.MEDICATION_INTAKE_TAKEN_AT_INVALID);
        }
    }

    private void validateIntakeRange(Instant from, Instant to) {
        if (from == null || to == null || !from.isBefore(to)) {
            throw new BusinessException(MedicationIntakeErrorCode.MEDICATION_INTAKE_RANGE_INVALID);
        }

        Duration requestedRange = Duration.between(from, to);

        if (requestedRange.compareTo(MAX_INTAKE_QUERY_RANGE) > 0) {
            throw new BusinessException(MedicationIntakeErrorCode.MEDICATION_INTAKE_RANGE_TOO_LARGE);
        }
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
