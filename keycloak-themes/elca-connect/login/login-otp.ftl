<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=!messagesPerField.existsError('totp'); section>
    <#if section = "header">
        ${msg("loginOtpTitle")}
    <#elseif section = "form">
        <form id="kc-otp-login-form" class="elca-form" action="${url.loginAction}" method="post" data-elca-auth-form data-loading-text="${msg('elcaVerifying')}">
            <input id="selectedCredentialId" type="hidden" name="selectedCredentialId" value="${otpLogin.selectedCredentialId!''}">

            <#if otpLogin.userOtpCredentials?size gt 1>
                <div class="elca-field">
                    <label for="selected-credential">${msg("loginChooseAuthenticator")}</label>
                    <select id="selected-credential" onchange="document.getElementById('selectedCredentialId').value=this.value">
                        <#list otpLogin.userOtpCredentials as credential>
                            <option value="${credential.id}" <#if credential.id == otpLogin.selectedCredentialId!''>selected</#if>>${credential.userLabel}</option>
                        </#list>
                    </select>
                </div>
            </#if>

            <div class="elca-field <#if messagesPerField.existsError('totp')>elca-field--error</#if>">
                <label for="otp">${msg("loginOtpOneTime")}</label>
                <input id="otp" class="elca-otp-input" name="otp" type="text" inputmode="numeric" autocomplete="one-time-code" maxlength="8" data-elca-otp autofocus aria-invalid="${messagesPerField.existsError('totp')?c}">
                <#if messagesPerField.existsError('totp')><span class="elca-field-error">${kcSanitize(messagesPerField.get('totp'))?no_esc}</span></#if>
            </div>

            <button class="elca-button elca-button--primary" name="login" type="submit">${msg("doLogIn")}</button>
        </form>
    </#if>
</@layout.registrationLayout>
