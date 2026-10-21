package com.elca.elcaconnect.medicalappointment.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.medicalappointment.dto.request.AppointmentReminderReplaceRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.AppointmentReminderResponse;
import com.elca.elcaconnect.medicalappointment.enums.AppointmentReminderStatus;
import com.elca.elcaconnect.medicalappointment.service.AppointmentReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments/{appointmentId}/reminders")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Appointment Reminders", description = "Quản lý các mốc nhắc lịch khám")
public class AppointmentReminderController {
    AppointmentReminderService reminderService;

    @GetMapping
    @Operation(summary = "Lấy danh sách nhắc lịch khám")
    public ResponseEntity<ApiResponse<List<AppointmentReminderResponse>>> getReminders(@PathVariable UUID appointmentId,
                                                                                       @RequestParam(required = false) AppointmentReminderStatus status) {
        List<AppointmentReminderResponse> response = reminderService.getReminders(appointmentId, status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping
    @Operation(summary = "Thay thế cấu hình nhắc lịch khám")
    public ResponseEntity<ApiResponse<List<AppointmentReminderResponse>>> replaceReminders(@PathVariable UUID appointmentId,
                                                                                           @Valid @RequestBody AppointmentReminderReplaceRequest request) {
        List<AppointmentReminderResponse> response = reminderService.replaceReminders(appointmentId, request);
        return ResponseEntity.ok(ApiResponse.success("Appointment reminders updated successfully", response));
    }

    @DeleteMapping
    @Operation(summary = "Hủy toàn bộ nhắc lịch khám đang chờ")
    public ResponseEntity<ApiResponse<Void>> cancelPendingReminders(@PathVariable UUID appointmentId) {
        reminderService.cancelPendingReminders(appointmentId);
        return ResponseEntity.ok(ApiResponse
                .<Void>success("Pending appointment reminders cancelled successfully", null));
    }
}
