package com.elca.keycloak.otp;

import org.keycloak.Config;
import org.keycloak.authentication.RequiredActionFactory;
import org.keycloak.authentication.RequiredActionProvider;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

public final class EmailOtpRequiredActionFactory implements RequiredActionFactory {

    private static final String DISPLAY_TEXT = "ELCA Email Verification OTP";
    private String pepper;

    @Override
    public RequiredActionProvider create(KeycloakSession session) {
        return new EmailOtpRequiredAction(pepper);
    }

    @Override
    public void init(Config.Scope config) {
        pepper = System.getenv("ELCA_EMAIL_OTP_PEPPER");

        if (pepper == null || pepper.length() < 32) {
            throw new IllegalStateException("ELCA_EMAIL_OTP_PEPPER must contain at least 32 characters.");
        }
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
        // No post-initialization is required.
    }

    @Override
    public String getId() {
        return EmailOtpRequiredAction.PROVIDER_ID;
    }

    @Override
    public String getDisplayText() {
        return DISPLAY_TEXT;
    }

    @Override
    public void close() {
        // No resources need to be released.
    }
}
