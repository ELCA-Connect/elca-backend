<#import "template.ftl" as layout>
<#import "password-commons.ftl" as passwordCommons>
<#import "password-validation.ftl" as validator>
<@layout.registrationLayout displayMessage=!messagesPerField.existsError('password','password-confirm'); section>
    <#if section = "header">
        ${msg("updatePasswordTitle")}
    <#elseif section = "form">
        <form id="kc-passwd-update-form" class="elca-form" action="${url.loginAction}" method="post" data-elca-auth-form data-loading-text="${msg('elcaSaving')}">
            <div class="elca-field <#if messagesPerField.existsError('password')>elca-field--error</#if>">
                <label for="password-new">${msg("passwordNew")}</label>
                <div class="elca-password">
                    <input id="password-new" name="password-new" type="password" autocomplete="new-password" autofocus aria-invalid="${messagesPerField.existsError('password')?c}">
                    <button class="elca-password-toggle" type="button" data-elca-password-toggle data-target="password-new" data-show-label="${msg('showPassword')}" data-hide-label="${msg('hidePassword')}" aria-label="${msg('showPassword')}" aria-pressed="false">
                        <svg data-elca-eye-show viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" d="M12 5c5.5 0 9.5 5.1 9.7 5.3a2.7 2.7 0 0 1 0 3.4C21.5 13.9 17.5 19 12 19S2.5 13.9 2.3 13.7a2.7 2.7 0 0 1 0-3.4C2.5 10.1 6.5 5 12 5Zm0 2c-4.3 0-7.7 3.9-8.1 4.5a.7.7 0 0 0 0 1C4.3 13.1 7.7 17 12 17s7.7-3.9 8.1-4.5a.7.7 0 0 0 0-1C19.7 10.9 16.3 7 12 7Zm0 2.2a2.8 2.8 0 1 1 0 5.6 2.8 2.8 0 0 1 0-5.6Z"/></svg>
                        <svg data-elca-eye-hide viewBox="0 0 24 24" aria-hidden="true" hidden><path fill="currentColor" d="m3.3 2 18.7 18.7-1.3 1.3-3.2-3.2A11 11 0 0 1 12 20C6.5 20 2.5 14.9 2.3 14.7a2.7 2.7 0 0 1 0-3.4A18 18 0 0 1 5 8.5L2 5.3 3.3 2Zm3.1 7.9a16 16 0 0 0-2.5 2.6.7.7 0 0 0 0 1C4.3 14.1 7.7 18 12 18c1.5 0 2.8-.4 4-1l-1.7-1.7a4 4 0 0 1-5.6-5.6L6.4 9.9Z"/></svg>
                    </button>
                </div>
                <#if messagesPerField.existsError('password')><span class="elca-field-error">${kcSanitize(messagesPerField.get('password'))?no_esc}</span></#if>
            </div>
            <div class="elca-field <#if messagesPerField.existsError('password-confirm')>elca-field--error</#if>">
                <label for="password-confirm">${msg("passwordConfirm")}</label>
                <div class="elca-password">
                    <input id="password-confirm" name="password-confirm" type="password" autocomplete="new-password" aria-invalid="${messagesPerField.existsError('password-confirm')?c}">
                    <button class="elca-password-toggle" type="button" data-elca-password-toggle data-target="password-confirm" data-show-label="${msg('showPassword')}" data-hide-label="${msg('hidePassword')}" aria-label="${msg('showPassword')}" aria-pressed="false">
                        <svg data-elca-eye-show viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" d="M12 5c5.5 0 9.5 5.1 9.7 5.3a2.7 2.7 0 0 1 0 3.4C21.5 13.9 17.5 19 12 19S2.5 13.9 2.3 13.7a2.7 2.7 0 0 1 0-3.4C2.5 10.1 6.5 5 12 5Zm0 2c-4.3 0-7.7 3.9-8.1 4.5a.7.7 0 0 0 0 1C4.3 13.1 7.7 17 12 17s7.7-3.9 8.1-4.5a.7.7 0 0 0 0-1C19.7 10.9 16.3 7 12 7Zm0 2.2a2.8 2.8 0 1 1 0 5.6 2.8 2.8 0 0 1 0-5.6Z"/></svg>
                        <svg data-elca-eye-hide viewBox="0 0 24 24" aria-hidden="true" hidden><path fill="currentColor" d="m3.3 2 18.7 18.7-1.3 1.3-3.2-3.2A11 11 0 0 1 12 20C6.5 20 2.5 14.9 2.3 14.7a2.7 2.7 0 0 1 0-3.4A18 18 0 0 1 5 8.5L2 5.3 3.3 2Zm3.1 7.9a16 16 0 0 0-2.5 2.6.7.7 0 0 0 0 1C4.3 14.1 7.7 18 12 18c1.5 0 2.8-.4 4-1l-1.7-1.7a4 4 0 0 1-5.6-5.6L6.4 9.9Z"/></svg>
                    </button>
                </div>
                <#if messagesPerField.existsError('password-confirm')><span class="elca-field-error">${kcSanitize(messagesPerField.get('password-confirm'))?no_esc}</span></#if>
            </div>

            <@passwordCommons.logoutOtherSessions/>

            <button class="elca-button elca-button--primary" id="kc-submit" name="login" type="submit">${msg("doSubmit")}</button>
            <#if isAppInitiatedAction??>
                <button class="elca-button elca-button--outline" id="kc-cancel" name="cancel-aia" value="true" type="submit" data-elca-secondary-action="true">${msg("doCancel")}</button>
            </#if>
        </form>

        <@validator.templates/>
        <@validator.script field="password-new"/>
    </#if>
</@layout.registrationLayout>
