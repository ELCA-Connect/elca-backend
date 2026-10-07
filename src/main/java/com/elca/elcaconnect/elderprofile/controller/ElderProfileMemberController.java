package com.elca.elcaconnect.elderprofile.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.elderprofile.dto.request.AddElderProfileMemberRequest;
import com.elca.elcaconnect.elderprofile.dto.request.UpdateElderProfileMemberRequest;
import com.elca.elcaconnect.elderprofile.dto.response.ElderProfileMemberResponse;
import com.elca.elcaconnect.elderprofile.service.ElderProfileMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.VERSION_INVALID;
import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.VERSION_REQUIRED;

@RestController
@RequestMapping("/api/v1/elder-profiles/{elderProfileId}/members")
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@PreAuthorize("hasRole('FAMILY_MEMBER')")
@Tag(
        name = "Thành viên quản lý hồ sơ",
        description = """
                Quản lý các thành viên gia đình được chia sẻ quyền truy cập
                vào một hồ sơ người lớn tuổi.
                Bao gồm xem danh sách, thêm thành viên, thay đổi quyền và thu hồi quyền.
                """
)
public class ElderProfileMemberController {
    ElderProfileMemberService memberService;

    @GetMapping
    @Operation(
            summary = "Lấy danh sách thành viên quản lý hồ sơ",
            description = """
                    Lấy danh sách các thành viên đang được cấp quyền truy cập
                    vào hồ sơ người lớn tuổi cùng vai trò OWNER, EDITOR hoặc VIEWER.
                    """
    )
    public ResponseEntity<ApiResponse<List<ElderProfileMemberResponse>>> getMembers(@PathVariable UUID elderProfileId) {
        List<ElderProfileMemberResponse> response = memberService.getMembers(elderProfileId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    @Operation(
            summary = "Thêm thành viên quản lý hồ sơ",
            description = """
                    Chia sẻ hồ sơ người lớn tuổi cho một người dùng khác
                    thông qua địa chỉ email và cấp quyền EDITOR hoặc VIEWER.
                    Chỉ OWNER của hồ sơ mới được phép thêm thành viên.
                    Người được thêm phải có hồ sơ app_user trong hệ thống.
                    """
    )
    public ResponseEntity<ApiResponse<ElderProfileMemberResponse>> addMember(@PathVariable UUID elderProfileId,
                                                                             @Valid @RequestBody AddElderProfileMemberRequest request) {
        ElderProfileMemberResponse response = memberService.addMember(elderProfileId, request);

        return ResponseEntity.ok(ApiResponse.success("Elder profile member added successfully.", response));
    }

    @PatchMapping("/{memberId}")
    @Operation(
            summary = "Cập nhật quyền của thành viên",
            description = """
                    Cập nhật vai trò truy cập hoặc mối quan hệ của một thành viên
                    đối với hồ sơ người lớn tuổi.
                    Chỉ OWNER của hồ sơ mới được phép thực hiện.
                    Không thể cấp thêm vai trò OWNER bằng endpoint này.
                    """
    )
    public ResponseEntity<ApiResponse<ElderProfileMemberResponse>> updateMember(@PathVariable UUID elderProfileId,
            @PathVariable UUID memberId, @Valid @RequestBody UpdateElderProfileMemberRequest request) {
        ElderProfileMemberResponse response = memberService.updateMember(elderProfileId, memberId, request);
        return ResponseEntity.ok(ApiResponse.success("Elder profile member updated successfully.", response));
    }

    @DeleteMapping("/{memberId}")
    @Operation(
            summary = "Thu hồi quyền truy cập của thành viên",
            description = """
                    Thu hồi quyền truy cập hồ sơ người lớn tuổi của một thành viên.
                    Dữ liệu thành viên không bị xóa vật lý mà chuyển sang trạng thái REVOKED.
                    Chỉ OWNER được phép thực hiện và không thể thu hồi chính OWNER.
                    Tham số version được dùng để kiểm soát cập nhật đồng thời.
                    """
    )
    public ResponseEntity<ApiResponse<Void>> revokeMember(@PathVariable UUID elderProfileId, @PathVariable UUID memberId,
                                                          @RequestParam @NotNull(message = VERSION_REQUIRED)
                                                          @PositiveOrZero(message = VERSION_INVALID) Long version) {
        memberService.revokeMember(elderProfileId, memberId, version);
        return ResponseEntity.ok(ApiResponse.<Void>success("Elder profile member access revoked successfully.", null));
    }
}
