package com.elca.elcaconnect.elderprofile.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.elderprofile.dto.request.CreateElderProfileRequest;
import com.elca.elcaconnect.elderprofile.dto.request.UpdateElderProfileRequest;
import com.elca.elcaconnect.elderprofile.dto.response.ElderProfileResponse;
import com.elca.elcaconnect.elderprofile.service.ElderProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.VERSION_INVALID;
import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.VERSION_REQUIRED;

@RestController
@RequestMapping("/api/v1/elder-profiles")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Hồ sơ người lớn tuổi",
        description = """
                Quản lý hồ sơ người lớn tuổi mà thành viên gia đình có quyền truy cập.
                Bao gồm tạo mới, xem danh sách, xem chi tiết, cập nhật và lưu trữ hồ sơ.
                """
)
public class ElderProfileController {
    ElderProfileService elderProfileService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Tạo hồ sơ người lớn tuổi",
            description = """
                    Tạo một hồ sơ người lớn tuổi mới.
                    Người dùng hiện tại tự động trở thành chủ sở hữu (OWNER)
                    và có toàn quyền quản lý hồ sơ vừa tạo.
                    """
    )
    public ResponseEntity<ApiResponse<ElderProfileResponse>> create( @Valid @RequestPart("data") CreateElderProfileRequest request,
                                                                     @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        ElderProfileResponse response = elderProfileService.create(request, avatar);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Elder profile created successfully.", response));
    }

    @GetMapping
    @Operation(
            summary = "Lấy danh sách hồ sơ người lớn tuổi",
            description = """
                    Lấy tất cả hồ sơ người lớn tuổi mà người dùng hiện tại
                    đang có quyền truy cập với vai trò OWNER, EDITOR hoặc VIEWER.
                    """
    )
    public ResponseEntity<ApiResponse<List<ElderProfileResponse>>> getMyProfiles() {
        List<ElderProfileResponse> response = elderProfileService.getMyProfiles();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{elderProfileId}")
    @Operation(
            summary = "Xem chi tiết hồ sơ người lớn tuổi",
            description = """
                    Lấy thông tin chi tiết của một hồ sơ người lớn tuổi.
                    Người dùng phải là thành viên đang hoạt động của hồ sơ.
                    """
    )
    public ResponseEntity<ApiResponse<ElderProfileResponse>> getById(@PathVariable UUID elderProfileId) {
        ElderProfileResponse response = elderProfileService.getById(elderProfileId);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping(value = "/{elderProfileId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Cập nhật hồ sơ người lớn tuổi",
            description = """
                    Cập nhật một phần thông tin hồ sơ người lớn tuổi.
                    Chỉ những trường được gửi trong request mới được cập nhật;
                    các trường không được gửi lên sẽ giữ nguyên giá trị hiện tại.
                    Người dùng phải có quyền OWNER hoặc EDITOR.
                    """
    )
    public ResponseEntity<ApiResponse<ElderProfileResponse>> update(@PathVariable UUID elderProfileId,
                                                                    @Valid @RequestPart("data") UpdateElderProfileRequest request,
                                                                    @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        ElderProfileResponse response = elderProfileService.update(elderProfileId, request, avatar);
        return ResponseEntity.ok(ApiResponse.success("Elder profile updated successfully.", response));
    }

    @DeleteMapping("/{elderProfileId}")
    @Operation(
            summary = "Lưu trữ hồ sơ người lớn tuổi",
            description = """
                    Chuyển hồ sơ người lớn tuổi sang trạng thái lưu trữ
                    thay vì xóa vật lý khỏi cơ sở dữ liệu.
                    Chỉ OWNER của hồ sơ mới được thực hiện thao tác này.
                    Tham số version được dùng để kiểm soát cập nhật đồng thời.
                    """
    )
    public ResponseEntity<ApiResponse<Void>> archive(@PathVariable UUID elderProfileId,
                                                     @RequestParam @NotNull(message = VERSION_REQUIRED)
                                                     @PositiveOrZero(message = VERSION_INVALID) Long version) {
        elderProfileService.archive(elderProfileId, version);
        return ResponseEntity.ok(ApiResponse.success("Elder profile archived successfully.", null));
    }
}
