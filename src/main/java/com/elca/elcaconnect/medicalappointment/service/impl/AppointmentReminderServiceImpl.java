package com.elca.elcaconnect.medicalappointment.service.impl;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.service.ElderProfileAccessService;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medicalappointment.dto.request.AppointmentReminderReplaceRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.AppointmentReminderResponse;
import com.elca.elcaconnect.medicalappointment.entity.AppointmentReminder;
import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
import com.elca.elcaconnect.medicalappointment.error.AppointmentReminderErrorCode;
import com.elca.elcaconnect.medicalappointment.error.MedicalAppointmentErrorCode;
import com.elca.elcaconnect.medicalappointment.mapper.AppointmentReminderMapper;
import com.elca.elcaconnect.medicalappointment.repository.AppointmentReminderRepository;
import com.elca.elcaconnect.medicalappointment.repository.MedicalAppointmentRepository;
import com.elca.elcaconnect.medicalappointment.service.AppointmentReminderService;

import java.util.List;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppointmentReminderServiceImpl implements AppointmentReminderService {
    static final int MAX_REMINDERS_PER_APPOINTMENT = 20;

    AppointmentReminderRepository reminderRepository;
    MedicalAppointmentRepository appointmentRepository;
    AppointmentReminderMapper reminderMapper;

    ElderProfileAccessService elderProfileAccessService;
    CurrentAppUserProvider currentAppUserProvider;

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentReminderResponse> getReminders(UUID appointmentId, AppointmentReminderStatus status) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointment(appointmentId);
        requireViewAccess(appointment, currentUser);

        List<AppointmentReminder> reminders;

        if (status == null) {
            reminders = reminderRepository.findAllByAppointment_AppointmentIdOrderByOffsetMinutesDesc(appointmentId);
        } else {
            reminders = reminderRepository.findAllByAppointment_AppointmentIdAndStatusOrderByOffsetMinutesDesc(appointmentId, status);
        }

        return reminders.stream()
                .map(reminderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<AppointmentReminderResponse> replaceReminders(UUID appointmentId, AppointmentReminderReplaceRequest request) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointmentForUpdate(appointmentId);
        requireEditAccess(appointment, currentUser);

        validateAppointmentModifiable(appointment);
        LinkedHashSet<Integer> requestedOffsets = validateAndNormalizeOffsets(request.offsetMinutes());
        Instant currentTime = Instant.now();

        LinkedHashMap<Integer, Instant> futureReminders = new LinkedHashMap<>();

        for (Integer offsetMinutes : requestedOffsets) {
            Instant remindAt = calculateRemindAt(appointment, offsetMinutes);

            if (remindAt.isAfter(currentTime)) {
                futureReminders.put(offsetMinutes, remindAt);
            }
        }

        if (futureReminders.isEmpty()) {
            throw new BusinessException(AppointmentReminderErrorCode.APPOINTMENT_REMINDER_NO_FUTURE_OFFSETS);
        }

        List<AppointmentReminder> existingReminders = reminderRepository
                .findAllByAppointment_AppointmentIdOrderByOffsetMinutesDesc(appointmentId);

        Map<Integer, AppointmentReminder> existingByOffset = existingReminders.stream()
                        .collect(Collectors.toMap(AppointmentReminder::getOffsetMinutes, Function.identity()));

        List<AppointmentReminder> remindersToSave = new ArrayList<>();
        List<AppointmentReminder> selectedReminders = new ArrayList<>();

        for (AppointmentReminder existingReminder : existingReminders) {
            boolean stillSelected = futureReminders.containsKey(existingReminder.getOffsetMinutes());

            if (!stillSelected && existingReminder.getStatus() == AppointmentReminderStatus.PENDING) {
                cancelReminder(existingReminder, currentTime);
                remindersToSave.add(existingReminder);
            }
        }

        for (Map.Entry<Integer, Instant> entry :
                futureReminders.entrySet()) {

            Integer offsetMinutes = entry.getKey();
            Instant remindAt = entry.getValue();

            AppointmentReminder existingReminder = existingByOffset.get(offsetMinutes);

            if (existingReminder == null) {
                AppointmentReminder newReminder = createReminder(appointment, offsetMinutes, remindAt);
                remindersToSave.add(newReminder);
                selectedReminders.add(newReminder);
                continue;
            }

            configureExistingReminder(existingReminder, remindAt);
            remindersToSave.add(existingReminder);
            selectedReminders.add(existingReminder);
        }

        reminderRepository.saveAllAndFlush(remindersToSave);
        selectedReminders.sort(Comparator.comparing(AppointmentReminder::getOffsetMinutes).reversed());

        return selectedReminders.stream()
                .map(reminderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void cancelPendingReminders(UUID appointmentId) {
        AppUser currentUser = requireCurrentUser();
        MedicalAppointment appointment = requireAppointmentForUpdate(appointmentId);

        requireEditAccess(appointment, currentUser);
        validateAppointmentModifiable(appointment);

        List<AppointmentReminder> pendingReminders = reminderRepository
                .findAllByAppointment_AppointmentIdAndStatusOrderByOffsetMinutesDesc(appointmentId, AppointmentReminderStatus.PENDING);

        if (pendingReminders.isEmpty()) {
            return;
        }

        Instant cancelledAt = Instant.now();
        pendingReminders.forEach(reminder -> cancelReminder(reminder, cancelledAt));
        reminderRepository.saveAllAndFlush(pendingReminders);
    }

    private AppointmentReminder createReminder(MedicalAppointment appointment, Integer offsetMinutes, Instant remindAt) {
        AppointmentReminder reminder = reminderMapper.toEntity(offsetMinutes);
        reminder.setAppointment(appointment);
        reminder.setRemindAt(remindAt);
        reminder.setStatus(AppointmentReminderStatus.PENDING);
        reminder.setTriggeredAt(null);
        reminder.setCancelledAt(null);

        return reminder;
    }

    private void configureExistingReminder(AppointmentReminder reminder, Instant newRemindAt) {
        boolean alreadyTriggeredForSameTime = reminder.getStatus() == AppointmentReminderStatus.TRIGGERED
                        && Objects.equals(reminder.getRemindAt(), newRemindAt);

        if (alreadyTriggeredForSameTime) {
            return;
        }

        reminder.setRemindAt(newRemindAt);
        reminder.setStatus(AppointmentReminderStatus.PENDING);
        reminder.setTriggeredAt(null);
        reminder.setCancelledAt(null);
    }

    private void cancelReminder(AppointmentReminder reminder, Instant cancelledAt) {
        reminder.setStatus(AppointmentReminderStatus.CANCELLED);
        reminder.setTriggeredAt(null);
        reminder.setCancelledAt(cancelledAt);
    }

    private Instant calculateRemindAt(MedicalAppointment appointment, Integer offsetMinutes) {
        return appointment.getAppointmentAt()
                .minus(offsetMinutes.longValue(), ChronoUnit.MINUTES);
    }

    private LinkedHashSet<Integer> validateAndNormalizeOffsets(List<Integer> offsets) {
        if (offsets == null || offsets.isEmpty()) {
            throw new BusinessException(AppointmentReminderErrorCode.APPOINTMENT_REMINDER_CONFIGURATION_REQUIRED);
        }

        if (offsets.size() > MAX_REMINDERS_PER_APPOINTMENT) {
            throw new BusinessException(AppointmentReminderErrorCode.APPOINTMENT_REMINDER_TOO_MANY_OFFSETS);
        }

        boolean containsInvalidOffset = offsets.stream()
                        .anyMatch(offset -> offset == null || offset <= 0);

        if (containsInvalidOffset) {
            throw new BusinessException(AppointmentReminderErrorCode.APPOINTMENT_REMINDER_OFFSET_INVALID);
        }

        LinkedHashSet<Integer> uniqueOffsets = new LinkedHashSet<>(offsets);

        if (uniqueOffsets.size() != offsets.size()) {
            throw new BusinessException(AppointmentReminderErrorCode.APPOINTMENT_REMINDER_OFFSETS_DUPLICATED);
        }

        return uniqueOffsets;
    }

    private void validateAppointmentModifiable(MedicalAppointment appointment) {
        if (appointment.getStatus() != MedicalAppointmentStatus.SCHEDULED) {
            throw new BusinessException(AppointmentReminderErrorCode.APPOINTMENT_REMINDER_MODIFICATION_NOT_ALLOWED);
        }
    }

    private AppUser requireCurrentUser() {
        return currentAppUserProvider.requireCurrentAppUser();
    }

    private MedicalAppointment requireAppointment(UUID appointmentId) {
        return appointmentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_NOT_FOUND));
    }

    private MedicalAppointment requireAppointmentForUpdate(UUID appointmentId) {
        return appointmentRepository.findOneByAppointmentId(appointmentId)
                .orElseThrow(() -> new BusinessException(MedicalAppointmentErrorCode.MEDICAL_APPOINTMENT_NOT_FOUND));
    }

    private void requireViewAccess(MedicalAppointment appointment, AppUser currentUser) {
        elderProfileAccessService.requireViewAccess(appointment.getElderProfile().getId(), currentUser.getId());
    }

    private void requireEditAccess(MedicalAppointment appointment, AppUser currentUser) {
        elderProfileAccessService.requireEditAccess(appointment.getElderProfile().getId(), currentUser.getId());
    }
}
