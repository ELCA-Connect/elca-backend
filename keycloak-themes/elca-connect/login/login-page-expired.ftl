<#import "template.ftl" as layout>
<@layout.registrationLayout; section>
    <#if section = "header">
        ${msg("pageExpiredTitle")}
    <#elseif section = "form">
        <p class="elca-instruction">${msg("expiredCodeMessage")}</p>
        <div class="elca-secondary-actions">
            <a id="loginRestartLink" class="elca-button elca-button--primary" href="${url.loginRestartFlowUrl}">${msg("doLogIn")}</a>
            <a id="loginContinueLink" class="elca-button elca-button--outline" href="${url.loginAction}">${msg("proceedWithAction")}</a>
        </div>
    </#if>
</@layout.registrationLayout>
