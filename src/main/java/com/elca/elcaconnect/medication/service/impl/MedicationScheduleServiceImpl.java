package com.elca.elcaconnect.medication.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medication.dto.request.MedicationScheduleCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationScheduleUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationScheduleResponse;
import com.elca.elcaconnect.medication.enums.MedicationRecurrenceType;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import com.elca.elcaconnect.medication.error.MedicationErrorCode;
import com.elca.elcaconnect.medication.error.MedicationScheduleErrorCode;
import com.elca.elcaconnect.medication.mapper.MedicationScheduleMapper;
import com.elca.elcaconnect.medication.entity.Medication;
import com.elca.elcaconnect.medication.entity.MedicationSchedule;
import com.elca.elcaconnect.medication.repository.MedicationRepository;
import com.elca.elcaconnect.medication.repository.MedicationScheduleRepository;
import com.elca.elcaconnect.medication.service.MedicationScheduleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationScheduleServiceImpl implements MedicationScheduleService {

    private static final String DEFAULT_ZONE_ID = "Asia/Ho_Chi_Minh";

    MedicationScheduleRepository scheduleRepository;
    MedicationRepository medicationRepository;
    MedicationScheduleMapper scheduleMapper;
    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    public MedicationScheduleResponse createMedicationSchedule(UUID medicationId, MedicationScheduleCreationRequest request) {
        AppUser currentUser = requireCurrentUser();

        Medication medication = requireMedication(medicationId);
        requireEditAccess(medication, currentUser);

        validateMedicationAvailable(medication);

        MedicationSchedule schedule = scheduleMapper.toEntity(request);
        schedule.setMedication(medication);
        schedule.setCreatedBy(currentUser);
        schedule.setStatus(MedicationScheduleStatus.ACTIVE);
        schedule.setArchivedAt(null);
        schedule.setZoneId(resolveZoneId(request.zoneId()));

        applyDaysForCreate(schedule, request.daysOfWeek());
        normalizeSchedule(schedule);
        validateDateRange(schedule);
        validateRecurrenceDays(schedule);

        MedicationSchedule savedSchedule = scheduleRepository.save(schedule);
        return scheduleMapper.toResponse(savedSchedule);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicationScheduleResponse getByMedicationScheduleId(UUID medicationId, UUID scheduleId) {
        AppUser currentUser = requireCurrentUser();
        Medication medication = requireMedication(medicationId);
        requireViewAccess(medication, currentUser);

        MedicationSchedule schedule = requireSchedule(medicationId, scheduleId);
        return scheduleMapper.toResponse(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicationScheduleResponse> getAllMedicationSchedules(UUID medicationId, MedicationScheduleStatus status) {
        AppUser currentUser = requireCurrentUser();
        Medication medication = requireMedication(medicationId);

        requireViewAccess(medication, currentUser);

        return findSchedules(medicationId, status)
                .stream()
                .map(scheduleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public MedicationScheduleResponse updateMedicationSchedule(UUID medicationId, UUID scheduleId, MedicationScheduleUpdateRequest request) {
        validateUpdateRequest(request);
        AppUser currentUser = requireCurrentUser();

        Medication medication = requireMedication(medicationId);
        requireEditAccess(medication, currentUser);

        validateMedicationAvailable(medication);
        MedicationSchedule schedule = requireSchedule(medicationId, scheduleId);

        validateScheduleNotArchived(schedule);
        validateWritableStatus(request.status());
        validateEndDateRequest(request);

        scheduleMapper.updateEntity(request, schedule);
        applyEndDateUpdate(schedule,request);

        applyDaysForUpdate(schedule, request.daysOfWeek());
        schedule.setZoneId(resolveZoneId(schedule.getZoneId()));
        normalizeSchedule(schedule);
        validateDateRange(schedule);
        validateRecurrenceDays(schedule);

        MedicationSchedule savedSchedule = scheduleRepository.save(schedule);
        return scheduleMapper.toResponse(savedSchedule);
    }

    @Override
    @Transactional
    public void archiveMedicationSchedule(UUID medicationId, UUID scheduleId) {
        AppUser currentUser = requireCurrentUser();
        Medication medication = requireMedication(medicationId);
        requireEditAccess(medication, currentUser);

        MedicationSchedule schedule = requireSchedule(medicationId, scheduleId);

        if (schedule.getStatus() == MedicationScheduleStatus.ARCHIVED) {
            return;
        }

        schedule.setStatus(MedicationScheduleStatus.ARCHIVED);
        schedule.setArchivedAt(Instant.now());
        scheduleRepository.save(schedule);
    }

    @Override
    @Transactional
    public MedicationScheduleResponse restoreMedicationSchedule(UUID medicationId, UUID scheduleId) {
        AppUser currentUser = requireCurrentUser();
        Medication medication = requireMedication(medicationId);
        requireEditAccess(medication, currentUser);

        validateMedicationAvailable(medication);

        MedicationSchedule schedule = requireSchedule(medicationId, scheduleId);

        if (schedule.getStatus() != MedicationScheduleStatus.ARCHIVED) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_NOT_ARCHIVED);
        }

        schedule.setStatus(MedicationScheduleStatus.INACTIVE);
        schedule.setArchivedAt(null);

        MedicationSchedule savedSchedule = scheduleRepository.save(schedule);
        return scheduleMapper.toResponse(savedSchedule);
    }

    private AppUser requireCurrentUser() {
        return currentAppUserProvider.requireCurrentAppUser();
    }

    private Medication requireMedication(UUID medicationId) {
        return medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException(MedicationErrorCode.MEDICATION_NOT_FOUND));
    }

    private MedicationSchedule requireSchedule(UUID medicationId, UUID scheduleId) {
        return scheduleRepository.findByScheduleIdAndMedication_MedicationId(scheduleId, medicationId)
                .orElseThrow(() -> new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_NOT_FOUND));
    }

    private void requireViewAccess(Medication medication, AppUser currentUser) {
        UUID elderProfileId = medication.getElderProfile().getId();
        elderProfileAccessService.requireViewAccess(elderProfileId, currentUser.getId());
    }

    private void requireEditAccess(Medication medication, AppUser currentUser) {
        UUID elderProfileId = medication.getElderProfile().getId();
        elderProfileAccessService.requireEditAccess(elderProfileId, currentUser.getId());
    }

    private List<MedicationSchedule> findSchedules(UUID medicationId, MedicationScheduleStatus status) {
        if (status == null) {
            return scheduleRepository.findAllByMedication_MedicationIdOrderByScheduledTimeAscStartDateAsc(medicationId);
        }

        return scheduleRepository.findAllByMedication_MedicationIdAndStatusOrderByScheduledTimeAscStartDateAsc(medicationId, status);
    }

    private void validateMedicationAvailable(Medication medication) {
        if (medication.getStatus() == MedicationStatus.ARCHIVED) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_NOT_AVAILABLE_FOR_SCHEDULING);
        }
    }

    private void validateScheduleNotArchived(MedicationSchedule schedule) {
        if (schedule.getStatus() == MedicationScheduleStatus.ARCHIVED) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_ARCHIVED);
        }
    }

    private void validateWritableStatus(MedicationScheduleStatus status) {
        if (status == MedicationScheduleStatus.ARCHIVED) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_STATUS_CHANGE_NOT_ALLOWED);
        }
    }

    private void applyDaysForCreate(MedicationSchedule schedule, Set<DayOfWeek> requestedDays) {
        schedule.getDaysOfWeek().clear();

        if (schedule.getRecurrenceType() == MedicationRecurrenceType.DAILY) {
            if (requestedDays != null && !requestedDays.isEmpty()) {
                throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_NOT_ALLOWED);
            }
            return;
        }

        if (requestedDays == null || requestedDays.isEmpty()) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_REQUIRED);
        }

        schedule.getDaysOfWeek().addAll(requestedDays);
    }

    private void applyDaysForUpdate(MedicationSchedule schedule, Set<DayOfWeek> requestedDays) {
        if (schedule.getRecurrenceType() == MedicationRecurrenceType.DAILY) {
            if (requestedDays != null && !requestedDays.isEmpty()) {
                throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_NOT_ALLOWED);
            }
            schedule.getDaysOfWeek().clear();
            return;
        }

        if (requestedDays == null) {
            if (schedule.getDaysOfWeek().isEmpty()) {
                throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_REQUIRED);
            }
            return;
        }

        if (requestedDays.isEmpty()) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_REQUIRED);
        }

        schedule.getDaysOfWeek().clear();
        schedule.getDaysOfWeek().addAll(requestedDays);
    }

    private void validateRecurrenceDays(MedicationSchedule schedule) {
        boolean hasDays = !schedule.getDaysOfWeek().isEmpty();

        if (schedule.getRecurrenceType() == MedicationRecurrenceType.DAILY && hasDays) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_NOT_ALLOWED);
        }

        if (schedule.getRecurrenceType() == MedicationRecurrenceType.WEEKLY && !hasDays) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DAYS_REQUIRED);
        }
    }

    private void validateEndDateRequest(MedicationScheduleUpdateRequest request) {
        boolean clearEndDate = Boolean.TRUE.equals(request.clearEndDate());

        if (clearEndDate && request.endDate() != null) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_END_DATE_CONFLICT);
        }
    }

    private void applyEndDateUpdate(MedicationSchedule schedule, MedicationScheduleUpdateRequest request) {
        if (Boolean.TRUE.equals(request.clearEndDate())) {
            schedule.setEndDate(null);
            return;
        }

        if (request.endDate() != null) {
            schedule.setEndDate(request.endDate());
        }
    }

    private void validateDateRange(MedicationSchedule schedule) {
        if (schedule.getEndDate() != null && schedule.getEndDate().isBefore(schedule.getStartDate())) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_DATE_RANGE_INVALID);
        }
    }

    private String resolveZoneId(String value) {
        String zoneId = stripToNull(value);

        if (zoneId == null) {
            zoneId = DEFAULT_ZONE_ID;
        }

        try {
            return ZoneId.of(zoneId).getId();
        } catch (DateTimeException exception) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_ZONE_ID_INVALID);
        }
    }

    private void normalizeSchedule(MedicationSchedule schedule) {
        schedule.setDoseUnit(schedule.getDoseUnit().strip());
    }

    private void validateUpdateRequest(MedicationScheduleUpdateRequest request) {
        boolean emptyRequest = request.doseAmount() == null
                        && request.doseUnit() == null
                        && request.scheduledTime() == null
                        && request.recurrenceType() == null
                        && request.daysOfWeek() == null
                        && request.startDate() == null
                        && request.endDate() == null
                        && !Boolean.TRUE.equals(request.clearEndDate())
                        && request.zoneId() == null
                        && request.status() == null;

        if (emptyRequest) {
            throw new BusinessException(MedicationScheduleErrorCode.MEDICATION_SCHEDULE_UPDATE_EMPTY);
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
