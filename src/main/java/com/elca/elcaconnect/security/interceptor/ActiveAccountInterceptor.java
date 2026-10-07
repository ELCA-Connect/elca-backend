package com.elca.elcaconnect.security.interceptor;

import com.elca.elcaconnect.identity.service.AppUserAccessValidator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActiveAccountInterceptor implements HandlerInterceptor {
    AppUserAccessValidator appUserAccessValidator;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            return true;
        }

        if (!authentication.isAuthenticated()) {
            return true;
        }

        String keycloakSubject = jwtAuthentication.getToken().getSubject();
        appUserAccessValidator.validateActiveAccount(keycloakSubject);
        return true;
    }

}
