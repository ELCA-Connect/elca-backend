package com.elca.elcaconnect.medication.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.medication.dto.response.MedicationIntakeResponse;
import com.elca.elcaconnect.medication.enums.MedicationIntakeStatus;
import com.elca.elcaconnect.medication.service.MedicationIntakeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/v1/elder-profiles/{elderProfileId}/medication-intakes")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@Tag(name = "Elder Medication Intakes", description = "Tra cứu các liều thuốc theo hồ sơ người lớn tuổi")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ElderMedicationIntakeController {
    MedicationIntakeService medicationIntakeService;

    @GetMapping
    @Operation(summary = "Lấy các liều thuốc theo khoảng thời gian",
            description = """
                    Trả về tất cả liều thuốc của một hồ sơ người lớn tuổi
                    trong khoảng [from, to). Có thể lọc theo trạng thái.
                    Khoảng thời gian tối đa là 31 ngày.
                    """
    )
    public ResponseEntity<ApiResponse<Page<MedicationIntakeResponse>>> getIntakes(@PathVariable UUID elderProfileId,
                                                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
                                                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
                                                                                  @RequestParam(required = false) MedicationIntakeStatus status,
                                                                                  @ParameterObject @PageableDefault(size = 50) Pageable pageable) {
        Page<MedicationIntakeResponse> response = medicationIntakeService.getIntakesByElderProfile(elderProfileId, from,
                to, status, pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
