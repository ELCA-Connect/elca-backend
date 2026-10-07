package com.elca.elcaconnect.identity.currentuser;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.identity.error.IdentityErrorCode;
import com.elca.elcaconnect.identity.repository.AppUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CurrentAppUserProvider {
    AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    public AppUser requireCurrentAppUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)
                || !authentication.isAuthenticated()) {
            throw new BusinessException(IdentityErrorCode.AUTHENTICATION_REQUIRED);
        }

        String keycloakSubject = jwtAuthentication.getToken().getSubject();

        return appUserRepository
                .findByKeycloakSubject(keycloakSubject)
                .orElseThrow(() -> new BusinessException(
                        IdentityErrorCode.APP_USER_NOT_INITIALIZED));
    }

}
