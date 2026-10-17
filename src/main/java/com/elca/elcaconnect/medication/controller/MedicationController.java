package com.elca.elcaconnect.medication.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.medication.dto.request.MedicationCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationResponse;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import com.elca.elcaconnect.medication.service.MedicationService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/elder-profiles/{elderProfileId}/medications")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Medication Management", description = "Quản lý danh sách thuốc của hồ sơ người lớn tuổi")
public class MedicationController {
    MedicationService medicationService;

    @PostMapping
    @Operation(summary = "Tạo thuốc mới",
            description = """
                    Tạo một thuốc mới cho hồ sơ người lớn tuổi.
                    Người thực hiện phải có quyền OWNER hoặc EDITOR.
                    """
    )
    public ResponseEntity<ApiResponse<MedicationResponse>> createMedication(
            @PathVariable UUID elderProfileId, @Valid @RequestBody MedicationCreationRequest request) {

        MedicationResponse response = medicationService.createMedication(elderProfileId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medication created successfully.", response));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách thuốc",
            description = """
                    Lấy danh sách thuốc của một hồ sơ người lớn tuổi.
                    Có thể lọc theo trạng thái ACTIVE, INACTIVE hoặc ARCHIVED.
                    Nếu không truyền status thì lấy tất cả trạng thái.
                    """
    )
    public ResponseEntity<ApiResponse<Page<MedicationResponse>>> getAll(
            @PathVariable UUID elderProfileId, @RequestParam(required = false) MedicationStatus status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {

        Page<MedicationResponse> response = medicationService.getAllMedications(elderProfileId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{medicationId}")
    @Operation(summary = "Xem chi tiết thuốc",
            description = """
                    Lấy thông tin chi tiết của một thuốc thuộc hồ sơ
                    người lớn tuổi. Người dùng phải có quyền xem hồ sơ.
                    """
    )
    public ResponseEntity<ApiResponse<MedicationResponse>> getById(@PathVariable UUID elderProfileId, @PathVariable UUID medicationId) {
        MedicationResponse response = medicationService.getMedicationById(elderProfileId, medicationId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{medicationId}")
    @Operation(summary = "Cập nhật thuốc",
            description = """
                    Cập nhật một hoặc nhiều thông tin của thuốc.
                    Chỉ những trường được truyền trong request mới được cập nhật.
                    Có thể cập nhật trạng thái ACTIVE hoặc INACTIVE.
                    Không được sử dụng endpoint này để chuyển thành ARCHIVED.
                    """
    )
    public ResponseEntity<ApiResponse<MedicationResponse>> update(@PathVariable UUID elderProfileId,
                                                                  @PathVariable UUID medicationId,
                                                                  @Valid @RequestBody MedicationUpdateRequest request) {

        MedicationResponse response = medicationService.updateMedication(elderProfileId, medicationId, request);
        return ResponseEntity.ok(ApiResponse.success("Medication updated successfully.", response));
    }

    @DeleteMapping("/{medicationId}")
    @Operation(summary = "Lưu trữ thuốc",
            description = """
                    Xóa mềm thuốc bằng cách chuyển trạng thái thành ARCHIVED.
                    Thuốc vẫn được lưu trong cơ sở dữ liệu và có thể khôi phục.
                    Người thực hiện phải có quyền OWNER hoặc EDITOR.
                    """
    )
    public ResponseEntity<ApiResponse<Void>> archive(@PathVariable UUID elderProfileId, @PathVariable UUID medicationId) {
        medicationService.archiveMedication(elderProfileId, medicationId);
        return ResponseEntity.ok(ApiResponse.<Void>success("Medication archived successfully.", null));
    }

    @PostMapping("/{medicationId}/restore")
    @Operation(summary = "Khôi phục thuốc",
            description = """
                    Khôi phục một thuốc đang có trạng thái ARCHIVED.
                    Sau khi khôi phục, thuốc được chuyển thành INACTIVE
                    để tránh tự động kích hoạt lại các lịch uống thuốc cũ.
                    """
    )
    public ResponseEntity<ApiResponse<MedicationResponse>> restore(@PathVariable UUID elderProfileId, @PathVariable UUID medicationId) {
        MedicationResponse response = medicationService.restoreMedication(elderProfileId, medicationId);
        return ResponseEntity.ok(ApiResponse.success("Medication restored successfully.", response));
    }
}
