package com.elca.elcaconnect.medication.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.medication.dto.request.MedicationScheduleCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationScheduleUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationScheduleResponse;
import com.elca.elcaconnect.medication.enums.MedicationScheduleStatus;
import com.elca.elcaconnect.medication.service.MedicationScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medications/{medicationId}/schedules")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Medication Schedules", description = "Quản lý lịch uống thuốc")
public class MedicationScheduleController {
    MedicationScheduleService medicationScheduleService;

    @PostMapping
    @Operation(summary = "Tạo lịch uống thuốc")
    public ResponseEntity<ApiResponse<MedicationScheduleResponse>> createMedicationSchedule(@PathVariable UUID medicationId,
                                                                                            @Valid @RequestBody MedicationScheduleCreationRequest request) {
        MedicationScheduleResponse response = medicationScheduleService.createMedicationSchedule(medicationId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medication schedule created successfully.", response));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách lịch uống thuốc")
    public ResponseEntity<ApiResponse<List<MedicationScheduleResponse>>> getAll(@PathVariable UUID medicationId,
                                                                                @RequestParam(required = false) MedicationScheduleStatus status) {
        List<MedicationScheduleResponse> response = medicationScheduleService.getAllMedicationSchedules(medicationId, status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{scheduleId}")
    @Operation(summary = "Xem chi tiết lịch uống thuốc")
    public ResponseEntity<ApiResponse<MedicationScheduleResponse>> getById(@PathVariable UUID medicationId, @PathVariable UUID scheduleId) {
        MedicationScheduleResponse response = medicationScheduleService.getByMedicationScheduleId(medicationId, scheduleId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{scheduleId}")
    @Operation(summary = "Cập nhật lịch uống thuốc")
    public ResponseEntity<ApiResponse<MedicationScheduleResponse>> update(@PathVariable UUID medicationId,
                                                                          @PathVariable UUID scheduleId,
                                                                          @Valid @RequestBody MedicationScheduleUpdateRequest request) {
        MedicationScheduleResponse response = medicationScheduleService.updateMedicationSchedule(medicationId, scheduleId, request);
        return ResponseEntity.ok(ApiResponse.success("Medication schedule updated successfully.", response));
    }

    @DeleteMapping("/{scheduleId}")
    @Operation(summary = "Lưu trữ lịch uống thuốc")
    public ResponseEntity<ApiResponse<Void>> archive(@PathVariable UUID medicationId, @PathVariable UUID scheduleId) {
        medicationScheduleService.archiveMedicationSchedule(medicationId, scheduleId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Medication schedule archived successfully.", null));
    }
}
