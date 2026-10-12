<#import "template.ftl" as layout>
<@layout.registrationLayout displayInfo=true displayMessage=!messagesPerField.existsError('username'); section>
    <#if section = "header">
        ${msg("emailForgotTitle")}
    <#elseif section = "form">
        <form id="kc-reset-password-form" class="elca-form" action="${url.loginAction}" method="post" data-elca-auth-form data-loading-text="${msg('elcaSending')}">
            <div class="elca-field <#if messagesPerField.existsError('username')>elca-field--error</#if>">
                <label for="username">${msg("email")}</label>
                <input id="username" name="username" type="email" value="${(auth.attemptedUsername!'')}" autocomplete="email" inputmode="email" autofocus aria-invalid="${messagesPerField.existsError('username')?c}">
                <#if messagesPerField.existsError('username')>
                    <span class="elca-field-error">${kcSanitize(messagesPerField.get('username'))?no_esc}</span>
                </#if>
            </div>

            <button class="elca-button elca-button--primary" type="submit">${msg("doSubmit")}</button>
            <div class="elca-secondary-actions">
                <a class="elca-button elca-button--outline" href="${url.loginUrl}">${msg("backToLogin")}</a>
            </div>
        </form>
    <#elseif section = "info">
        <span>${msg("emailInstruction")}</span>
    </#if>
</@layout.registrationLayout>
