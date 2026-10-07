package com.elca.elcaconnect.identity.service;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.identity.entity.AppUserStatus;
import com.elca.elcaconnect.identity.error.IdentityErrorCode;
import com.elca.elcaconnect.identity.repository.AppUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppUserAccessValidator {
    AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    public void validateActiveAccount(String keycloakSubject) {
        AppUser appUser = appUserRepository
                .findByKeycloakSubject(keycloakSubject)
                .orElseThrow(() -> new BusinessException(IdentityErrorCode.APP_USER_NOT_INITIALIZED));

        AppUserStatus status = appUser.getStatus();

        if (status == AppUserStatus.BLOCKED) {
            throw new BusinessException(IdentityErrorCode.ACCOUNT_BLOCKED);
        }

        if (status == AppUserStatus.INACTIVE) {
            throw new BusinessException(IdentityErrorCode.ACCOUNT_INACTIVE);
        }
    }
}
