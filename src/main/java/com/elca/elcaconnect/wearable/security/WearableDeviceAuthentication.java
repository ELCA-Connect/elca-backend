package com.elca.elcaconnect.wearable.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public class WearableDeviceAuthentication extends AbstractAuthenticationToken {
    private final WearableDevicePrincipal principal;

    public WearableDeviceAuthentication(WearableDevicePrincipal principal) {
        super(List.of(new SimpleGrantedAuthority("ROLE_DEVICE")));
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public WearableDevicePrincipal getPrincipal() {
        return principal;
    }

    @Override
    public String getName() {
        return principal.deviceId().toString();
    }
}
