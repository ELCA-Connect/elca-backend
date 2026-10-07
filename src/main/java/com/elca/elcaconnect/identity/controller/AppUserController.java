package com.elca.elcaconnect.identity.controller;

import com.elca.elcaconnect.common.api.ApiResponse;
import com.elca.elcaconnect.identity.dto.AppUserResponse;
import com.elca.elcaconnect.identity.dto.ChangeAppUserStatusRequest;
import com.elca.elcaconnect.identity.dto.UpdateProfileRequest;
import com.elca.elcaconnect.identity.service.AppUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Người dùng",
        description = """
                Quản lý hồ sơ người dùng trong hệ thống ELCA Connect.
                Tài khoản xác thực được quản lý bởi Keycloak,
                còn thông tin nghiệp vụ của người dùng được lưu trong app_user.
                """
)
public class AppUserController {
    AppUserService appUserService;


    /**
     * Frontend gọi ngay sau khi Keycloak login/register thành công.
     * Endpoint này idempotent theo keycloak_subject.
     */
    @PostMapping("/me/bootstrap")
    @Operation(
            summary = "Khởi tạo hồ sơ người dùng hiện tại",
            description = """
                    Frontend gọi endpoint này sau khi người dùng đăng nhập,
                    đăng ký hoặc đăng nhập bằng Google thông qua Keycloak thành công.

                    Hệ thống sẽ tạo app_user nếu chưa tồn tại hoặc trả về
                    app_user hiện tại nếu đã được khởi tạo trước đó.

                    Thao tác có tính idempotent theo keycloak_subject,
                    vì vậy frontend có thể gọi lại mà không tạo dữ liệu trùng lặp.
                    """
    )
    @PreAuthorize("hasAnyRole('FAMILY_MEMBER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppUserResponse>> bootstrap(@AuthenticationPrincipal Jwt jwt) {
        AppUserResponse response = appUserService.bootstrap(jwt);
        return ResponseEntity.ok(ApiResponse.success("User session initialized successfully", response));
    }

    /**
     * Chỉ lấy profile đã tồn tại.
     */
    @GetMapping("/me")
    @Operation(
            summary = "Lấy hồ sơ người dùng hiện tại",
            description = """
                    Lấy thông tin app_user tương ứng với người dùng
                    đang đăng nhập dựa trên subject trong JWT của Keycloak.

                    Endpoint chỉ đọc hồ sơ đã tồn tại và không tự động
                    tạo app_user mới.
                    """
    )
    @PreAuthorize("hasAnyRole('FAMILY_MEMBER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppUserResponse>> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        AppUserResponse response = appUserService.getCurrentUser(jwt);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Cập nhật profile ứng dụng.
     */
    @PatchMapping("/me")
    @Operation(
            summary = "Cập nhật hồ sơ người dùng hiện tại",
            description = """
                    Cập nhật một phần thông tin hồ sơ ứng dụng của người dùng
                    đang đăng nhập, chẳng hạn họ tên hoặc số điện thoại.

                    Endpoint này không thay đổi mật khẩu, email đăng nhập,
                    MFA hoặc thông tin xác thực được Keycloak quản lý.
                    """
    )
    @PreAuthorize("hasAnyRole('FAMILY_MEMBER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppUserResponse>> updateProfile(@AuthenticationPrincipal Jwt jwt,
                                                                      @Valid @RequestBody UpdateProfileRequest request) {
        AppUserResponse response = appUserService.updateProfile(jwt, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{userId}/status")
    @Operation(
            summary = "Thay đổi trạng thái người dùng",
            description = """
                    Cho phép ADMIN thay đổi trạng thái nghiệp vụ của app_user
                    thành ACTIVE, INACTIVE hoặc BLOCKED.

                    Khi người dùng không ở trạng thái ACTIVE, hệ thống sẽ
                    từ chối quyền truy cập vào các API được bảo vệ.

                    Endpoint chỉ thay đổi trạng thái trong cơ sở dữ liệu ứng dụng,
                    không trực tiếp khóa tài khoản tương ứng trong Keycloak.
                    """
    )
    public ResponseEntity<ApiResponse<AppUserResponse>> changeStatus(@PathVariable UUID userId,
            @Valid @RequestBody ChangeAppUserStatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        AppUserResponse response = appUserService.changeStatus(
                        userId,
                        request.status(),
                        jwt.getSubject());

        return ResponseEntity.ok(ApiResponse.success("User status updated successfully", response));
    }
}
