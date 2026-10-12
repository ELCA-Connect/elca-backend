<#import "theme-resources.ftl" as themeResourceTags>
<#macro registrationLayout bodyClass="" displayInfo=false displayMessage=true displayRequiredFields=false>
    <!DOCTYPE html>
    <html lang="vi" dir="ltr">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
        <meta name="color-scheme" content="light">
        <meta name="theme-color" content="#00685D">
    <title>${title!'ELCA Connect'}</title>

    <#if properties.meta?has_content>
        <#list properties.meta?split(' ') as meta>
            <meta name="${meta?split('==')[0]}" content="${meta?split('==')[1]}">
        </#list>
    </#if>

    <link rel="icon" href="${url.resourcesPath}/img/favicon.svg" type="image/svg+xml">

    <#if themeResources?? && themeResources.stylesCommon?has_content>
        <@themeResourceTags.renderStyles themeResources.stylesCommon url.resourcesCommonPath />
    <#elseif properties.stylesCommon?has_content>
        <#list properties.stylesCommon?split(' ') as style>
            <link href="${url.resourcesCommonPath}/${style}" rel="stylesheet">
        </#list>
    </#if>

    <#if themeResources?? && themeResources.styles?has_content>
        <@themeResourceTags.renderStyles themeResources.styles url.resourcesPath />
    <#elseif properties.styles?has_content>
        <#list properties.styles?split(' ') as style>
            <link href="${url.resourcesPath}/${style}" rel="stylesheet">
        </#list>
    </#if>

    <#if themeResources?? && themeResources.scripts?has_content>
        <@themeResourceTags.renderScripts themeResources.scripts url.resourcesPath "text/javascript" />
    <#elseif properties.scripts?has_content>
        <#list properties.scripts?split(' ') as script>
            <script src="${url.resourcesPath}/${script}" defer></script>
        </#list>
    </#if>

    <#if scripts??>
        <#list scripts as script>
            <script src="${script}" defer></script>
        </#list>
    </#if>

    <script type="module" src="${url.resourcesPath}/js/passwordVisibility.js"></script>
</head>
<body class="elca-auth-page ${bodyClass}" data-page-id="${pageId!'unknown'}">
    <div class="elca-auth-card">
        <header class="elca-auth-hero" aria-label="ELCA Connect">
            <div class="elca-auth-brand">ELCA Connect</div>

            <svg class="elca-auth-pattern" viewBox="0 0 390 176" aria-hidden="true" focusable="false">
                <g transform="translate(318 77) rotate(16)">
                    <path d="M-8 -31h16v23h23V8H8v23H-8V8h-23V-8h23z" />
                </g>
                <path d="M242 105c-8-12-24-4-12 10l12 11 12-11c12-14-4-22-12-10z" />
                <path d="M249 160c-8-12-24-4-12 10l12 11 12-11c12-14-4-22-12-10z" />
            </svg>

            <svg class="elca-auth-wave" viewBox="0 0 390 86" preserveAspectRatio="none" aria-hidden="true" focusable="false">
                <path d="M0 26C55 5 103 6 149 22c50 17 72 55 129 61 43 5 78-5 112-27V86H0Z" />
            </svg>
        </header>

        <main class="elca-auth-main">
            <div class="elca-auth-header-row">
                <h1 id="kc-page-title" class="elca-auth-title"><#nested "header"></h1>
            </div>

            <div class="elca-auth-body">
                <#if displayRequiredFields>
                    <p class="elca-required-note">*${msg("requiredFields")}</p>
                </#if>

                <#if auth?has_content && auth.showUsername() && !auth.showResetCredentials()>
                    <div class="elca-field">
                        <label for="kc-attempted-username">${msg("email")}</label>
                        <input id="kc-attempted-username" value="${auth.attemptedUsername}" readonly>
                        <a class="elca-touch-link" href="${url.loginRestartFlowUrl}">${msg("restartLoginTooltip")}</a>
                    </div>
                    <#nested "show-username">
                </#if>

                <#if displayMessage && message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
                    <div class="elca-alert" role="alert" aria-live="polite">
                        ${kcSanitize(message.summary)?no_esc}
                    </div>
                </#if>

                <#nested "form">
                <#nested "socialProviders">

                <#if displayInfo>
                    <div class="elca-auth-footer" id="kc-info">
                        <#nested "info">
                    </div>
                </#if>
            </div>
        </main>
    </div>
</body>
</html>
</#macro>
