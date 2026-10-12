<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=!messagesPerField.existsError('otp','code'); section>
    <#if section = "header">
        ${msg("elcaEmailOtpTitle")}
    <#elseif section = "form">
        <p class="elca-instruction">${msg("elcaEmailOtpInstruction")}</p>

        <form id="kc-email-otp-form" class="elca-form" action="${url.loginAction}" method="post" data-elca-auth-form data-loading-text="${msg('elcaVerifying')}">
            <div class="elca-field <#if messagesPerField.existsError('otp','code')>elca-field--error</#if>">
                <label for="otp">${msg("elcaEmailOtpLabel")}</label>
                <input id="otp" class="elca-otp-input" name="otp" type="text" inputmode="numeric" autocomplete="one-time-code" maxlength="8" data-elca-otp data-mirror="code" autofocus aria-invalid="${messagesPerField.existsError('otp','code')?c}">
                <input id="code" name="code" type="hidden" value="">
                <#if messagesPerField.existsError('otp','code')>
                    <span class="elca-field-error">${kcSanitize(messagesPerField.getFirstError('otp','code'))?no_esc}</span>
                </#if>
            </div>

            <button class="elca-button elca-button--primary" name="login" type="submit">${msg("elcaVerify")}</button>
            <button class="elca-resend" name="resend" value="true" type="submit" data-elca-secondary-action="true">${msg("elcaResendOtp")}</button>
        </form>
    </#if>
</@layout.registrationLayout>
