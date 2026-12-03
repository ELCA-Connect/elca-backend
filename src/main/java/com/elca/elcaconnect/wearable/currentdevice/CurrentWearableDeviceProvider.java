package com.elca.elcaconnect.wearable.currentdevice;

import com.elca.elcaconnect.wearable.security.WearableDeviceAuthentication;
import com.elca.elcaconnect.wearable.security.WearableDevicePrincipal;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentWearableDeviceProvider {
    public WearableDevicePrincipal requireCurrentDevice() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof WearableDeviceAuthentication wearableAuthentication)
                || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Wearable device authentication is required.");
        }

        return wearableAuthentication.getPrincipal();
    }
}
