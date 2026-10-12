<#import "template.ftl" as layout>
<#import "register-commons.ftl" as registerCommons>
<#import "password-validation.ftl" as validator>
<@layout.registrationLayout displayMessage=messagesPerField.exists('global') displayRequiredFields=true; section>
    <#if section = "header">
        ${msg("registerTitle")}

    <#elseif section = "form">
        <form id="kc-register-form"
              class="elca-form"
              action="${url.registrationAction}"
              method="post"
              data-elca-auth-form
              data-loading-text="${msg('elcaRegistering')}">
            <#if !realm.registrationEmailAsUsername>
                <div class="elca-field <#if messagesPerField.existsError('username')>elca-field--error</#if>">
                    <label for="username">${msg("username")} <span class="elca-required">*</span></label>
                    <input id="username" name="username" type="text" value="${(register.formData.username!'')}" autocomplete="username" aria-invalid="${messagesPerField.existsError('username')?c}">
                    <#if messagesPerField.existsError('username')><span class="elca-field-error">${kcSanitize(messagesPerField.get('username'))?no_esc}</span></#if>
                </div>
            </#if>

            <div class="elca-field <#if messagesPerField.existsError('email')>elca-field--error</#if>">
                <label for="email">${msg("email")} <span class="elca-required">*</span></label>
                <input id="email" name="email" type="email" value="${(register.formData.email!'')}" autocomplete="email" inputmode="email" aria-invalid="${messagesPerField.existsError('email')?c}">
                <#if messagesPerField.existsError('email')><span class="elca-field-error">${kcSanitize(messagesPerField.get('email'))?no_esc}</span></#if>
            </div>

            <#if passwordRequired??>
                <div class="elca-field <#if messagesPerField.existsError('password')>elca-field--error</#if>">
                    <label for="password">${msg("password")} <span class="elca-required">*</span></label>
                    <div class="elca-password">
                        <input id="password" name="password" type="password" autocomplete="new-password" aria-invalid="${messagesPerField.existsError('password')?c}">
                        <button class="elca-password-toggle" type="button" data-elca-password-toggle data-target="password" data-show-label="${msg('showPassword')}" data-hide-label="${msg('hidePassword')}" aria-label="${msg('showPassword')}" aria-pressed="false">
                            <svg data-elca-eye-show viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" d="M12 5c5.5 0 9.5 5.1 9.7 5.3a2.7 2.7 0 0 1 0 3.4C21.5 13.9 17.5 19 12 19S2.5 13.9 2.3 13.7a2.7 2.7 0 0 1 0-3.4C2.5 10.1 6.5 5 12 5Zm0 2c-4.3 0-7.7 3.9-8.1 4.5a.7.7 0 0 0 0 1C4.3 13.1 7.7 17 12 17s7.7-3.9 8.1-4.5a.7.7 0 0 0 0-1C19.7 10.9 16.3 7 12 7Zm0 2.2a2.8 2.8 0 1 1 0 5.6 2.8 2.8 0 0 1 0-5.6Z"/></svg>
                            <svg data-elca-eye-hide viewBox="0 0 24 24" aria-hidden="true" hidden><path fill="currentColor" d="m3.3 2 18.7 18.7-1.3 1.3-3.2-3.2A11 11 0 0 1 12 20C6.5 20 2.5 14.9 2.3 14.7a2.7 2.7 0 0 1 0-3.4A18 18 0 0 1 5 8.5L2 5.3 3.3 2Zm3.1 7.9a16 16 0 0 0-2.5 2.6.7.7 0 0 0 0 1C4.3 14.1 7.7 18 12 18c1.5 0 2.8-.4 4-1l-1.7-1.7a4 4 0 0 1-5.6-5.6L6.4 9.9Z"/></svg>
                        </button>
                    </div>
                    <#if messagesPerField.existsError('password')><span class="elca-field-error">${kcSanitize(messagesPerField.get('password'))?no_esc}</span></#if>
                </div>

                <div class="elca-field <#if messagesPerField.existsError('password-confirm')>elca-field--error</#if>">
                    <label for="password-confirm">${msg("passwordConfirm")} <span class="elca-required">*</span></label>
                    <div class="elca-password">
                        <input id="password-confirm" name="password-confirm" type="password" autocomplete="new-password" aria-invalid="${messagesPerField.existsError('password-confirm')?c}">
                        <button class="elca-password-toggle" type="button" data-elca-password-toggle data-target="password-confirm" data-show-label="${msg('showPassword')}" data-hide-label="${msg('hidePassword')}" aria-label="${msg('showPassword')}" aria-pressed="false">
                            <svg data-elca-eye-show viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" d="M12 5c5.5 0 9.5 5.1 9.7 5.3a2.7 2.7 0 0 1 0 3.4C21.5 13.9 17.5 19 12 19S2.5 13.9 2.3 13.7a2.7 2.7 0 0 1 0-3.4C2.5 10.1 6.5 5 12 5Zm0 2c-4.3 0-7.7 3.9-8.1 4.5a.7.7 0 0 0 0 1C4.3 13.1 7.7 17 12 17s7.7-3.9 8.1-4.5a.7.7 0 0 0 0-1C19.7 10.9 16.3 7 12 7Zm0 2.2a2.8 2.8 0 1 1 0 5.6 2.8 2.8 0 0 1 0-5.6Z"/></svg>
                            <svg data-elca-eye-hide viewBox="0 0 24 24" aria-hidden="true" hidden><path fill="currentColor" d="m3.3 2 18.7 18.7-1.3 1.3-3.2-3.2A11 11 0 0 1 12 20C6.5 20 2.5 14.9 2.3 14.7a2.7 2.7 0 0 1 0-3.4A18 18 0 0 1 5 8.5L2 5.3 3.3 2Zm3.1 7.9a16 16 0 0 0-2.5 2.6.7.7 0 0 0 0 1C4.3 14.1 7.7 18 12 18c1.5 0 2.8-.4 4-1l-1.7-1.7a4 4 0 0 1-5.6-5.6L6.4 9.9Z"/></svg>
                        </button>
                    </div>
                    <#if messagesPerField.existsError('password-confirm')><span class="elca-field-error">${kcSanitize(messagesPerField.get('password-confirm'))?no_esc}</span></#if>
                </div>
            </#if>

            <div class="elca-field <#if messagesPerField.existsError('firstName')>elca-field--error</#if>">
                <label for="firstName">${msg("firstName")} <span class="elca-required">*</span></label>
                <input id="firstName" name="firstName" type="text" value="${(register.formData.firstName!'')}" autocomplete="given-name" aria-invalid="${messagesPerField.existsError('firstName')?c}">
                <#if messagesPerField.existsError('firstName')><span class="elca-field-error">${kcSanitize(messagesPerField.get('firstName'))?no_esc}</span></#if>
            </div>

            <div class="elca-field <#if messagesPerField.existsError('lastName')>elca-field--error</#if>">
                <label for="lastName">${msg("lastName")} <span class="elca-required">*</span></label>
                <input id="lastName" name="lastName" type="text" value="${(register.formData.lastName!'')}" autocomplete="family-name" aria-invalid="${messagesPerField.existsError('lastName')?c}">
                <#if messagesPerField.existsError('lastName')><span class="elca-field-error">${kcSanitize(messagesPerField.get('lastName'))?no_esc}</span></#if>
            </div>

            <@registerCommons.termsAcceptance/>

            <#if recaptchaRequired?? && (recaptchaVisible!false)>
                <div class="form-group">
                    <div class="g-recaptcha" data-size="compact" data-sitekey="${recaptchaSiteKey}" data-action="${recaptchaAction}"></div>
                </div>
            </#if>

            <#if recaptchaRequired?? && !(recaptchaVisible!false)>
                <button class="elca-button elca-button--primary g-recaptcha" data-sitekey="${recaptchaSiteKey}" data-callback="onSubmitRecaptcha" data-action="${recaptchaAction}" type="submit" id="kc-submit">${msg("doRegister")}</button>
                <script>function onSubmitRecaptcha(){document.getElementById("kc-register-form").requestSubmit();}</script>
            <#else>
                <button class="elca-button elca-button--primary" type="submit" id="kc-submit">${msg("doRegister")}</button>
            </#if>

            <div class="elca-auth-footer">
                <a class="elca-touch-link" href="${url.loginUrl}">${msg("backToLogin")}</a>
            </div>
        </form>

        <@validator.templates/>
        <@validator.script field="password"/>
    </#if>
</@layout.registrationLayout>
