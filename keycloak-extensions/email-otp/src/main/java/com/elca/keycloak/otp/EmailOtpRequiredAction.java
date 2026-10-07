package com.elca.keycloak.otp;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.keycloak.authentication.RequiredActionContext;
import org.keycloak.authentication.RequiredActionProvider;
import org.keycloak.email.EmailException;
import org.keycloak.email.EmailSenderProvider;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.sessions.AuthenticationSessionModel;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

public final class EmailOtpRequiredAction implements RequiredActionProvider {

    public static final String PROVIDER_ID = "elca-email-otp";

    private static final Logger LOG = Logger.getLogger(EmailOtpRequiredAction.class);

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final String OTP_HASH_NOTE = "elca.email.otp.hash";
    private static final String OTP_EXPIRES_AT_NOTE = "elca.email.otp.expires-at";
    private static final String OTP_ATTEMPTS_NOTE = "elca.email.otp.attempts";
    private static final String OTP_LAST_SENT_AT_NOTE = "elca.email.otp.last-sent-at";

    private static final int OTP_LENGTH = 6;
    private static final int OTP_TTL_SECONDS = 300;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;

    private static final String VERIFY_ACTION = "verify";
    private static final String RESEND_ACTION = "resend";

    private final byte[] pepper;

    EmailOtpRequiredAction(String pepper) {
        this.pepper = pepper.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void evaluateTriggers(RequiredActionContext context) {
        if (!context.getUser().isEmailVerified()) {
            context.getUser().addRequiredAction(PROVIDER_ID);
        }
    }

    @Override
    public void requiredActionChallenge(RequiredActionContext context) {
        if (context.getUser().isEmailVerified()) {
            context.success();
            return;
        }

        String email = context.getUser().getEmail();

        if (email == null || email.isBlank()) {
            renderForm(context, "Your account does not have an email address.", null);
            return;
        }

        AuthenticationSessionModel authenticationSession = context.getAuthenticationSession();

        if (authenticationSession.getAuthNote(OTP_HASH_NOTE) == null) {
            try {
                generateAndSendOtp(context);
            } catch (EmailException exception) {
                LOG.errorf(exception, "Failed to send email OTP for userId=%s", context.getUser().getId());

                renderForm(context, "We could not send the verification code. Please try again.", null);
                return;
            }
        }

        renderForm(context, null, null);
    }

    @Override
    public void processAction(RequiredActionContext context) {
        MultivaluedMap<String, String> formData = context.getHttpRequest().getDecodedFormParameters();
        String action = formData.getFirst("action");

        if (RESEND_ACTION.equals(action)) {
            processResend(context);
            return;
        }

        processVerification(context, formData.getFirst("otp"));
    }

    private void processVerification(RequiredActionContext context, String submittedOtp) {
        AuthenticationSessionModel authenticationSession = context.getAuthenticationSession();

        if (submittedOtp == null || !submittedOtp.trim().matches("[0-9]{" + OTP_LENGTH + "}")) {
            renderForm(context, "The verification code must contain exactly 6 digits.", null);
            return;
        }

        String storedHash = authenticationSession.getAuthNote(OTP_HASH_NOTE);

        if (storedHash == null) {
            renderForm(context, "No verification code is active. Please request a new code.", null);
            return;
        }

        long now = Instant.now().getEpochSecond();
        long expiresAt = parseLong(authenticationSession.getAuthNote(OTP_EXPIRES_AT_NOTE), 0);

        if (now > expiresAt) {
            renderForm(context, "The verification code has expired. Please request a new code.", null);
            return;
        }

        int attempts = (int) parseLong(authenticationSession.getAuthNote(OTP_ATTEMPTS_NOTE), 0);

        if (attempts >= MAX_ATTEMPTS) {
            renderForm(context, "Too many incorrect attempts. Please request a new code.", null);
            return;
        }

        attempts++;

        authenticationSession.setAuthNote(OTP_ATTEMPTS_NOTE, String.valueOf(attempts));

        String calculatedHash = hashOtp(context.getUser().getId(), submittedOtp.trim());

        if (!constantTimeEquals(storedHash, calculatedHash)) {
            int remainingAttempts = MAX_ATTEMPTS - attempts;

            String message = remainingAttempts > 0
                    ? "The verification code is incorrect. "
                    + remainingAttempts + " attempt(s) remaining."
                    : "Too many incorrect attempts. Please request a new code.";

            renderForm(context, message, null);
            return;
        }

        context.getUser().setEmailVerified(true);
        clearOtpState(authenticationSession);
        context.success();
    }

    private void processResend(RequiredActionContext context) {
        AuthenticationSessionModel authenticationSession = context.getAuthenticationSession();

        long now = Instant.now().getEpochSecond();
        long lastSentAt = parseLong(authenticationSession.getAuthNote(OTP_LAST_SENT_AT_NOTE), 0);

        long remainingCooldown = RESEND_COOLDOWN_SECONDS - (now - lastSentAt);

        if (remainingCooldown > 0) {
            renderForm(context, "Please wait " + remainingCooldown + " second(s) before requesting another code.", null);
            return;
        }

        try {
            generateAndSendOtp(context);
            renderForm(context, null, "A new verification code has been sent.");
        } catch (EmailException exception) {
            LOG.errorf(exception, "Failed to resend email OTP for userId=%s", context.getUser().getId());
            renderForm(context, "We could not send a new verification code. Please try again.", null);
        }
    }

    private void generateAndSendOtp(RequiredActionContext context) throws EmailException {
        String otp = String.format(Locale.ROOT, "%06d", SECURE_RANDOM.nextInt(1_000_000));

        String textBody = """
                Your ELCA Connect verification code is: %s

                This code expires in 5 minutes.

                If you did not request this code, you can ignore this email.
                """.formatted(otp);

        String htmlBody = """
                <!DOCTYPE html>
                <html lang="en">
                <body style="font-family:Arial,sans-serif;color:#1f2937">
                    <h2>Verify your ELCA Connect account</h2>
                    <p>Your verification code is:</p>
                    <p style="font-size:32px;font-weight:bold;
                              letter-spacing:8px;color:#2563eb">
                        %s
                    </p>
                    <p>This code expires in 5 minutes.</p>
                    <p>If you did not request this code, you can ignore this email.</p>
                </body>
                </html>
                """.formatted(otp);

        EmailSenderProvider emailSender = context
                .getSession()
                .getProvider(EmailSenderProvider.class);

        emailSender.send(
                context.getRealm().getSmtpConfig(),
                context.getUser(),
                "Your ELCA Connect verification code",
                textBody,
                htmlBody
        );

        long now = Instant.now().getEpochSecond();

        AuthenticationSessionModel authenticationSession = context.getAuthenticationSession();

        authenticationSession.setAuthNote(OTP_HASH_NOTE, hashOtp(context.getUser().getId(), otp));

        authenticationSession.setAuthNote(OTP_EXPIRES_AT_NOTE, String.valueOf(now + OTP_TTL_SECONDS));

        authenticationSession.setAuthNote(OTP_ATTEMPTS_NOTE, "0");

        authenticationSession.setAuthNote(OTP_LAST_SENT_AT_NOTE, String.valueOf(now));
    }

    private void renderForm(RequiredActionContext context, String errorMessage, String statusMessage) {
        AuthenticationSessionModel authenticationSession = context.getAuthenticationSession();

        long now = Instant.now().getEpochSecond();
        long lastSentAt = parseLong(authenticationSession.getAuthNote(OTP_LAST_SENT_AT_NOTE), 0);

        long remainingCooldown = Math.max(0, RESEND_COOLDOWN_SECONDS - (now - lastSentAt));

        LoginFormsProvider form = context.form()
                .setAttribute("maskedEmail", maskEmail(context.getUser().getEmail()))
                .setAttribute("resendCooldownSeconds", remainingCooldown);

        if (errorMessage != null) {
            form.setAttribute("otpError", errorMessage);
        }

        if (statusMessage != null) {
            form.setAttribute("otpStatus", statusMessage);
        }

        Response response = form.createForm("email-otp.ftl");
        context.challenge(response);
    }

    private String hashOtp(String userId, String otp) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(pepper, "HmacSHA256"));

            byte[] result = mac.doFinal((userId + ":" + otp).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(result);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to calculate OTP hash.", exception);
        }
    }

    private boolean constantTimeEquals(String first, String second) {
        return MessageDigest.isEqual(first.getBytes(StandardCharsets.UTF_8),
                second.getBytes(StandardCharsets.UTF_8));
    }

    private void clearOtpState(AuthenticationSessionModel authenticationSession) {
        authenticationSession.removeAuthNote(OTP_HASH_NOTE);
        authenticationSession.removeAuthNote(OTP_EXPIRES_AT_NOTE);
        authenticationSession.removeAuthNote(OTP_ATTEMPTS_NOTE);
        authenticationSession.removeAuthNote(OTP_LAST_SENT_AT_NOTE);
    }

    private long parseLong(String value, long defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }

        int separatorIndex = email.indexOf('@');
        String localPart = email.substring(0, separatorIndex);
        String domain = email.substring(separatorIndex);

        if (localPart.isEmpty()) {
            return "***" + domain;
        }

        return localPart.charAt(0) + "***" + domain;
    }

    @Override
    public void close() {
        // No resources need to be released.
    }
}