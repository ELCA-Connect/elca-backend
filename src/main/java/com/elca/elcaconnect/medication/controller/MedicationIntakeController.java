package com.elca.elcaconnect.medication.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.medication.dto.request.MedicationMarkTakenRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationSkipIntakeRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationIntakeResponse;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.service.MedicationIntakeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medication-intakes")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@Tag(name = "Medication Intake", description = "Quản lý lịch sử uống thuốc")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MedicationIntakeController {

    MedicationIntakeService medicationIntakeService;

    @GetMapping("/{intakeId}")
    @Operation(summary = "Xem chi tiết một lần uống thuốc")
    public ResponseEntity<ApiResponse<MedicationIntakeResponse>> getById(@PathVariable UUID intakeId) {
        MedicationIntakeResponse response = medicationIntakeService.getIntakeById(intakeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Xem lịch sử uống thuốc theo thuốc")
    public ResponseEntity<ApiResponse<Page<MedicationIntakeResponse>>> getAll(@RequestParam UUID medicationId,
                                                                              @RequestParam(required = false) MedicationIntakeStatus status,
                                                                              @ParameterObject @PageableDefault(size = 20) Pageable pageable) {

        Page<MedicationIntakeResponse> response = medicationIntakeService.getAllIntakesByMedication(medicationId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{intakeId}/taken")
    @Operation(summary = "Đánh dấu đã uống thuốc")
    public ResponseEntity<ApiResponse<MedicationIntakeResponse>> markTaken(@PathVariable UUID intakeId,
                                                                           @Valid @RequestBody MedicationMarkTakenRequest request) {
        MedicationIntakeResponse response = medicationIntakeService.markIntakeTaken(intakeId, request);
        return ResponseEntity.ok(ApiResponse.success("Medication intake marked as taken successfully.", response));
    }

    @PostMapping("/{intakeId}/skip")
    @Operation(summary = "Đánh dấu bỏ qua lần uống thuốc")
    public ResponseEntity<ApiResponse<MedicationIntakeResponse>> skip(@PathVariable UUID intakeId,
                                                                      @Valid @RequestBody MedicationSkipIntakeRequest request) {
        MedicationIntakeResponse response = medicationIntakeService.skipIntake(intakeId, request);
        return ResponseEntity.ok(ApiResponse.success("Medication intake skipped successfully.", response));
    }
}
