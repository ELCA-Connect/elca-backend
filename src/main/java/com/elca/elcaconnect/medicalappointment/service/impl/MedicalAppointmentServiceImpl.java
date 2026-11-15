package com.elca.elcaconnect.medicalappointment.service.impl;

import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCancelRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCreationRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentUpdateRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.MedicalAppointmentResponse;
import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
import com.elca.elcaconnect.medicalappointment.error.MedicalAppointmentErrorCode;
import com.elca.elcaconnect.medicalappointment.mapper.MedicalAppointmentMapper;
import com.elca.elcaconnect.medicalappointment.repository.MedicalAppointmentRepository;
import com.elca.elcaconnect.medicalappointment.service.AppointmentReminderLifecycleService;
import com.elca.elcaconnect.medicalappointment.service.MedicalAppointmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicalAppointmentServiceImpl implements MedicalAppointmentService {

    MedicalAppointmentRepository appointmentRepository;
    MedicalAppointmentMapper appointmentMapper;
    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;
    AppointmentReminderLifecycleService reminderLifecycleService;

    @Override
    @Transactional
    public MedicalAppointmentResponse createAppointment(UUID elderProfileId, MedicalAppointmentCreationRequest request) {
        AppUser currentUser = requireCurrentUser();
        var member = elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());

        Instant currentTime = Instant.now();
        validateFutureAppointmentTime(request.appointmentAt(), currentTime);
        validateZoneId(request.zoneId());

        MedicalAppointment appointment = appointmentMapper.toEntity(request);
        appointment.setElderProfile(member.getElderProfile());
        appointment.setCreatedBy(currentUser);
        appointment.setStatus(MedicalAppointmentStatus.SCHEDULED);
        normalizeAppointment(appointment);

        MedicalAppointment savedAppointment = appointmentRepository.saveAndFlush(appointment);
        return appointmentMapper.toResponse(savedAppointment);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalAppointmentResponse getAppointmentById(UUID appointmentId) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointment(appointmentId);
        requireViewAccess(appointment, currentUser);

        return appointmentMapper.toResponse(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicalAppointmentResponse> getAppointments(UUID elderProfileId, MedicalAppointmentStatus status, Instant from, Instant to, Pageable pageable) {
        AppUser currentUser = requireCurrentUser();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());

        validateDateRange(from, to);
        Page<MedicalAppointment> appointmentPage;

        boolean hasStatus = status != null;
        boolean hasDateRange = from != null && to != null;

        if (hasStatus && hasDateRange) {
            appointmentPage = appointmentRepository.findAllByElderProfile_IdAndStatusAndAppointmentAtBetween(elderProfileId, status, from, to, pageable);

        } else if (hasStatus) {
            appointmentPage = appointmentRepository.findAllByElderProfile_IdAndStatus(elderProfileId, status, pageable);

        } else if (hasDateRange) {
            appointmentPage = appointmentRepository.findAllByElderProfile_IdAndAppointmentAtBetween(elderProfileId, from, to, pageable);

        } else {
            appointmentPage = appointmentRepository.findAllByElderProfile_Id(elderProfileId, pageable);
        }

        return appointmentPage.map(appointmentMapper::toResponse);
    }

    @Override
    @Transactional
    public MedicalAppointmentResponse updateAppointment(UUID appointmentId, MedicalAppointmentUpdateRequest request) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointmentForUpdate(appointmentId);
        requireEditAccess(appointment, currentUser);

        validateUpdateAllowed(appointment);
        validateUpdateRequest(request);
        validateDurationUpdate(request);

        if (request.appointmentAt() != null) {
            validateFutureAppointmentTime(request.appointmentAt(), Instant.now());
        }

        if (request.zoneId() != null) {
            validateZoneId(request.zoneId());
        }

        Instant previousAppointmentAt = appointment.getAppointmentAt();

        appointmentMapper.updateEntity(request, appointment);

        if (Boolean.TRUE.equals(request.clearEstimatedDuration())) {
            appointment.setEstimatedDurationMinutes(null);
        }

        normalizeAppointment(appointment);
        boolean appointmentTimeChanged = !Objects.equals(previousAppointmentAt, appointment.getAppointmentAt());

        MedicalAppointment savedAppointment = appointmentRepository.saveAndFlush(appointment);

        if (appointmentTimeChanged) {
            reminderLifecycleService.rescheduleReminders(savedAppointment);
        }

        return appointmentMapper.toResponse(savedAppointment);
    }

    @Override
    @Transactional
    public MedicalAppointmentResponse completeAppointment(UUID appointmentId) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointmentForUpdate(appointmentId);
        requireEditAccess(appointment, currentUser);

        validateCompletionAllowed(appointment);
        reminderLifecycleService.cancelPendingReminders(appointment);

        appointment.setStatus(MedicalAppointmentStatus.COMPLETED);
        appointment.setCompletedAt(Instant.now());
        appointment.setCancelledAt(null);
        appointment.setCancellationReason(null);

        MedicalAppointment savedAppointment = appointmentRepository.saveAndFlush(appointment);
        return appointmentMapper.toResponse(savedAppointment);
    }

    @Override
    @Transactional
    public MedicalAppointmentResponse cancelAppointment(UUID appointmentId, MedicalAppointmentCancelRequest request) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointmentForUpdate(appointmentId);
        requireEditAccess(appointment, currentUser);

        validateCancellationAllowed(appointment);
        reminderLifecycleService.cancelPendingReminders(appointment);

        appointment.setStatus(MedicalAppointmentStatus.CANCELLED);
        appointment.setCompletedAt(null);
        appointment.setCancelledAt(Instant.now());
        appointment.setCancellationReason(stripToNull(request.cancellationReason()));

        MedicalAppointment savedAppointment = appointmentRepository.saveAndFlush(appointment);
        return appointmentMapper.toResponse(savedAppointment);
    }


    private AppUser requireCurrentUser() {
        return currentAppUserProvider.requireCurrentAppUser();
    }

    private MedicalAppointment requireAppointment(UUID appointmentId) {
        return appointmentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_NOT_FOUND));
    }

    private void requireViewAccess(MedicalAppointment appointment, AppUser currentUser) {
        UUID elderProfileId = appointment.getElderProfile().getId();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());
    }

    private void requireEditAccess(MedicalAppointment appointment, AppUser currentUser) {
        UUID elderProfileId = appointment.getElderProfile().getId();
        elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());
    }

    private MedicalAppointment requireAppointmentForUpdate(UUID appointmentId) {
        return appointmentRepository.findOneByAppointmentId(appointmentId)
                .orElseThrow(() -> new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_NOT_FOUND));
    }

    private void validateUpdateAllowed(MedicalAppointment appointment) {
        if (appointment.getStatus() != MedicalAppointmentStatus.SCHEDULED) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_UPDATE_NOT_ALLOWED);
        }
    }

    private void validateCompletionAllowed(MedicalAppointment appointment) {
        if (appointment.getStatus() != MedicalAppointmentStatus.SCHEDULED) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_COMPLETION_NOT_ALLOWED);
        }
    }

    private void validateCancellationAllowed(MedicalAppointment appointment) {
        if (appointment.getStatus() != MedicalAppointmentStatus.SCHEDULED) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_CANCELLATION_NOT_ALLOWED);
        }
    }

    private void validateFutureAppointmentTime(Instant appointmentAt, Instant currentTime) {
        if (appointmentAt == null || !appointmentAt.isAfter(currentTime)) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_TIME_MUST_BE_FUTURE);
        }
    }

    private void validateZoneId(String zoneId) {
        if (zoneId == null || zoneId.isBlank()) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_ZONE_ID_INVALID);
        }

        try {
            ZoneId.of(zoneId.strip());
        } catch (DateTimeException exception) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_ZONE_ID_INVALID);
        }
    }

    private void validateDateRange(Instant from, Instant to) {
        boolean onlyOneBoundaryProvided = (from == null) != (to == null);

        if (onlyOneBoundaryProvided) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_DATE_RANGE_INVALID);
        }

        if (from != null && from.isAfter(to)) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_DATE_RANGE_INVALID);
        }
    }

    private void validateDurationUpdate(MedicalAppointmentUpdateRequest request) {
        boolean providesDuration = request.estimatedDurationMinutes() != null;
        boolean clearsDuration = Boolean.TRUE.equals(request.clearEstimatedDuration());

        if (providesDuration && clearsDuration) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_DURATION_UPDATE_CONFLICT);
        }
    }

    private void validateUpdateRequest(MedicalAppointmentUpdateRequest request) {
        boolean hasEffectiveClearCommand = Boolean.TRUE.equals(request.clearEstimatedDuration());

        boolean emptyRequest = request.title() == null
                        && request.appointmentType() == null
                        && request.reason() == null
                        && request.doctorName() == null
                        && request.specialty() == null
                        && request.facilityName() == null
                        && request.facilityAddress() == null
                        && request.facilityPhone() == null
                        && request.appointmentAt() == null
                        && request.zoneId() == null
                        && request.estimatedDurationMinutes() == null
                        && request.notes() == null
                        && !hasEffectiveClearCommand;

        if (emptyRequest) {
            throw new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_UPDATE_EMPTY);
        }
    }

    private void normalizeAppointment(MedicalAppointment appointment) {
        if (appointment.getTitle() != null) {
            appointment.setTitle(appointment.getTitle().strip());
        }

        appointment.setAppointmentType(stripToNull(appointment.getAppointmentType()));
        appointment.setReason(stripToNull(appointment.getReason()));
        appointment.setDoctorName(stripToNull(appointment.getDoctorName()));
        appointment.setSpecialty(stripToNull(appointment.getSpecialty()));
        appointment.setFacilityName(stripToNull(appointment.getFacilityName()));
        appointment.setFacilityAddress(stripToNull(appointment.getFacilityAddress()));
        appointment.setFacilityPhone(stripToNull(appointment.getFacilityPhone()));
        appointment.setNotes(stripToNull(appointment.getNotes()));

        if (appointment.getZoneId() != null) {
            appointment.setZoneId(appointment.getZoneId().strip());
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
