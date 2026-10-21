package com.elca.elcaconnect.medicalappointment.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCancelRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCreationRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentUpdateRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.MedicalAppointmentResponse;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
import com.elca.elcaconnect.medicalappointment.service.MedicalAppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Medical Appointments", description = "Quản lý lịch khám của người lớn tuổi")
public class MedicalAppointmentController {
    MedicalAppointmentService medicalAppointmentService;

    @PostMapping
    @Operation(summary = "Tạo lịch khám")
    public ResponseEntity<ApiResponse<MedicalAppointmentResponse>> createAppointment(@RequestParam UUID elderProfileId,
                                                                                     @Valid @RequestBody MedicalAppointmentCreationRequest request) {

        MedicalAppointmentResponse response = medicalAppointmentService.createAppointment(elderProfileId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medical appointment created successfully", response));
    }

    @GetMapping("/{appointmentId}")
    @Operation(summary = "Xem chi tiết lịch khám")
    public ResponseEntity<ApiResponse<MedicalAppointmentResponse>> getAppointmentById(@PathVariable UUID appointmentId) {
        MedicalAppointmentResponse response = medicalAppointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách lịch khám")
    public ResponseEntity<ApiResponse<Page<MedicalAppointmentResponse>>> getAppointments(@RequestParam UUID elderProfileId,
                                                                                         @RequestParam(required = false) MedicalAppointmentStatus status,
                                                                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
                                                                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
                                                                                         @PageableDefault(page = 0, size = 20, sort = "appointmentAt") Pageable pageable) {

        Page<MedicalAppointmentResponse> response = medicalAppointmentService.getAppointments(elderProfileId, status, from, to, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{appointmentId}")
    @Operation(summary = "Cập nhật lịch khám")
    public ResponseEntity<ApiResponse<MedicalAppointmentResponse>> updateAppointment(@PathVariable UUID appointmentId,
                                                                                     @Valid @RequestBody MedicalAppointmentUpdateRequest request) {
        MedicalAppointmentResponse response = medicalAppointmentService.updateAppointment(appointmentId, request);
        return ResponseEntity.ok(ApiResponse.success("Medical appointment updated successfully", response));
    }

    @PatchMapping("/{appointmentId}/complete")
    @Operation(summary = "Đánh dấu lịch khám đã hoàn thành")
    public ResponseEntity<ApiResponse<MedicalAppointmentResponse>> completeAppointment(@PathVariable UUID appointmentId) {

        MedicalAppointmentResponse response = medicalAppointmentService.completeAppointment(appointmentId);
        return ResponseEntity.ok(ApiResponse.success("Medical appointment completed successfully", response));
    }

    @PatchMapping("/{appointmentId}/cancel")
    @Operation(summary = "Hủy lịch khám")
    public ResponseEntity<ApiResponse<MedicalAppointmentResponse>> cancelAppointment(@PathVariable UUID appointmentId,
                                                                                     @Valid @RequestBody MedicalAppointmentCancelRequest request) {
        MedicalAppointmentResponse response = medicalAppointmentService.cancelAppointment(appointmentId, request);
        return ResponseEntity.ok(ApiResponse.success("Medical appointment cancelled successfully", response));
    }
}
