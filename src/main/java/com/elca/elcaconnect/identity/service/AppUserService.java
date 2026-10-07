package com.elca.elcaconnect.identity.service;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.identity.dto.AppUserResponse;
import com.elca.elcaconnect.identity.dto.UpdateProfileRequest;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.identity.entity.AppUserStatus;
import com.elca.elcaconnect.identity.error.IdentityErrorCode;
import com.elca.elcaconnect.identity.mapper.AppUserMapper;
import com.elca.elcaconnect.identity.repository.AppUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppUserService {
    AppUserRepository appUserRepository;
    AppUserMapper appUserMapper;

    /**
     * Gọi tự động sau khi login/register thành công.
     * Tạo app_user nếu chưa tồn tại và đồng bộ email nếu đã tồn tại.
     */
    @Transactional
    public AppUserResponse bootstrap(Jwt jwt) {
        AppUser appUser = synchronize(jwt);
        return appUserMapper.toResponse(appUser);
    }

    /**
     * Chỉ đọc profile hiện tại.
     * Không tự động tạo app_user.
     */
    public AppUserResponse getCurrentUser(Jwt jwt) {
        String keycloakSubject = requireValue(jwt.getSubject());
        AppUser appUser = findActiveUser(keycloakSubject);
        return appUserMapper.toResponse(appUser);
    }

    /**
     * Chỉ cập nhật dữ liệu profile thuộc quyền quản lý của ELCA.
     */
    @Transactional
    public AppUserResponse updateProfile(Jwt jwt, UpdateProfileRequest request) {
        String keycloakSubject = requireValue(jwt.getSubject());
        AppUser appUser = findActiveUser(keycloakSubject);

        appUserMapper.updateProfile(request, appUser);
        AppUser savedUser = appUserRepository.saveAndFlush(appUser);
        return appUserMapper.toResponse(savedUser);
    }

    @Transactional
    public AppUserResponse changeStatus(UUID userId, AppUserStatus requestedStatus, String currentAdminSubject) {
        AppUser appUser = appUserRepository
                .findById(userId)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.APP_USER_NOT_FOUND));

        preventAdminSelfLock(appUser, requestedStatus, currentAdminSubject);
        validateStatusTransition(appUser.getStatus(), requestedStatus);

        if (appUser.getStatus() == requestedStatus) {
            return appUserMapper.toResponse(appUser);
        }

        appUser.changeStatus(requestedStatus);
        AppUser savedUser = appUserRepository.saveAndFlush(appUser);

        return appUserMapper.toResponse(savedUser);
    }

    private void preventAdminSelfLock(AppUser targetUser, AppUserStatus requestedStatus, String currentAdminSubject) {
        boolean changingOwnAccount = targetUser.getKeycloakSubject().equals(currentAdminSubject);

        boolean denyingAccess = requestedStatus == AppUserStatus.INACTIVE
                || requestedStatus == AppUserStatus.BLOCKED;

        if (changingOwnAccount && denyingAccess) {
            throw new BusinessException(IdentityErrorCode.ADMIN_SELF_STATUS_CHANGE_NOT_ALLOWED);
        }
    }

    private void validateStatusTransition(AppUserStatus currentStatus, AppUserStatus requestedStatus) {
        if (currentStatus == requestedStatus) {
            return;
        }

        if (currentStatus == AppUserStatus.BLOCKED && requestedStatus == AppUserStatus.INACTIVE) {
            throw new BusinessException(IdentityErrorCode.INVALID_STATUS_TRANSITION);
        }
    }

    private AppUser synchronize(Jwt jwt) {
        String keycloakSubject = requireValue(jwt.getSubject());

        String email = normalizeEmail(requireValue(jwt.getClaimAsString("email")));

        String firstName = normalizeNullable(jwt.getClaimAsString("given_name"));

        String lastName = normalizeNullable(jwt.getClaimAsString("family_name"));

        return appUserRepository
                .findByKeycloakSubject(keycloakSubject)
                .map(existingUser -> synchronizeExistingUser(existingUser, email))
                .orElseGet(() ->
                        createNewUser(
                                keycloakSubject,
                                email,
                                firstName,
                                lastName
                        )
                );
    }

    private AppUser createNewUser(
            String keycloakSubject,
            String email,
            String firstName,
            String lastName
    ) {
        AppUser newUser = AppUser.create(
                keycloakSubject,
                email,
                firstName,
                lastName
        );

        return appUserRepository.saveAndFlush(
                newUser
        );
    }

    private AppUser synchronizeExistingUser(
            AppUser appUser,
            String email
    ) {
        validateActive(appUser);

        if (!Objects.equals(appUser.getEmail(), email)) {
            appUser.synchronizeEmail(email);

            return appUserRepository.saveAndFlush(appUser);
        }

        return appUser;
    }

    private AppUser findActiveUser(String keycloakSubject) {
        AppUser appUser = appUserRepository
                .findByKeycloakSubject(keycloakSubject)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.APP_USER_NOT_FOUND));

        validateActive(appUser);

        return appUser;
    }

    private void validateActive(AppUser appUser) {
        if (!appUser.isActive()) {
            throw new BusinessException(IdentityErrorCode.APP_USER_NOT_ACTIVE);
        }
    }

    private String requireValue(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(IdentityErrorCode.INVALID_IDENTITY_TOKEN);
        }

        return value.trim();
    }

    private String normalizeEmail(String email) {
        return email
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
