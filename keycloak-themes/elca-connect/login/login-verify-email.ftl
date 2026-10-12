<#import "template.ftl" as layout>
<@layout.registrationLayout displayInfo=!isAppInitiatedAction??; section>
    <#if section = "header">
        ${msg("emailVerifyTitle")}
    <#elseif section = "form">
        <p class="elca-instruction">
            <#if verifyEmail??>${msg("emailVerifyInstruction1", verifyEmail)}<#else>${msg("emailVerifyInstruction4", user.email)}</#if>
        </p>

        <#if isAppInitiatedAction??>
            <form id="kc-verify-email-form" action="${url.loginAction}" method="post" data-elca-auth-form data-loading-text="${msg('elcaSending')}">
                <#if verifyEmail??>
                    <button class="elca-button elca-button--primary" id="kc-resend" type="submit">${msg("emailVerifyResend")}</button>
                <#else>
                    <button class="elca-button elca-button--primary" id="kc-send" type="submit">${msg("emailVerifySend")}</button>
                </#if>
                <button class="elca-button elca-button--outline" id="kc-cancel" name="cancel-aia" value="true" type="submit" data-elca-secondary-action="true">${msg("doCancel")}</button>
            </form>
        </#if>
    <#elseif section = "info">
        <span>${msg("emailVerifyInstruction2")} <a href="${url.loginAction}">${msg("doClickHere")}</a> ${msg("emailVerifyInstruction3")}</span>
    </#if>
</@layout.registrationLayout>
