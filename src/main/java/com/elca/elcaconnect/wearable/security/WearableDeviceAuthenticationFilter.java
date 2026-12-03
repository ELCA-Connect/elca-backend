package com.elca.elcaconnect.wearable.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class WearableDeviceAuthenticationFilter extends OncePerRequestFilter {
    private static final String DEVICE_PREFIX =
            "Device ";

    private final WearableDeviceAuthenticator authenticator;
    private final WearableAuthenticationFailureWriter failureWriter;

    public WearableDeviceAuthenticationFilter(WearableDeviceAuthenticator authenticator,
            WearableAuthenticationFailureWriter failureWriter) {
        this.authenticator = authenticator;
        this.failureWriter = failureWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getServletPath().startsWith("/api/v1/device/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (!hasDevicePrefix(authorizationHeader)) {
            failureWriter.write(response, WearableAuthenticationException.invalidCredential());
            return;
        }

        String deviceToken = authorizationHeader.substring(DEVICE_PREFIX.length()).strip();

        try {
            WearableDevicePrincipal principal = authenticator.authenticate(deviceToken
            );

            WearableDeviceAuthentication authentication = new WearableDeviceAuthentication(principal);
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            filterChain.doFilter(request, response);

        } catch (WearableAuthenticationException exception) {
            SecurityContextHolder.clearContext();
            failureWriter.write(response, exception);
        }
    }

    private boolean hasDevicePrefix(String authorizationHeader) {
        if (authorizationHeader == null) {
            return false;
        }

        return authorizationHeader.regionMatches(
                true,
                0,
                DEVICE_PREFIX,
                0,
                DEVICE_PREFIX.length()
        );
    }
}
