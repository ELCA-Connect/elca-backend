<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=!messagesPerField.existsError('username','password') displayInfo=realm.password && realm.registrationAllowed && !registrationDisabled??; section>
    <#if section = "header">
        ${msg("loginAccountTitle")}

    <#elseif section = "form">
        <#if realm.password>
            <form id="kc-form-login"
                  class="elca-form"
                  action="${url.loginAction}"
                  method="post"
                  data-elca-auth-form
                  data-loading-text="${msg('elcaSigningIn')}">
                <#if !usernameHidden??>
                    <div class="elca-field <#if messagesPerField.existsError('username','password')>elca-field--error</#if>">
                        <label for="username">
                            <#if !realm.loginWithEmailAllowed>${msg("username")}<#elseif !realm.registrationEmailAsUsername>${msg("usernameOrEmail")}<#else>${msg("email")}</#if>
                        </label>
                        <input id="username"
                               name="username"
                               type="text"
                               value="${(login.username!'')}"
                               autocomplete="username"
                               inputmode="email"
                               autofocus
                               aria-invalid="${messagesPerField.existsError('username','password')?c}">
                        <#if messagesPerField.existsError('username','password')>
                            <span class="elca-field-error" aria-live="polite">
                                ${kcSanitize(messagesPerField.getFirstError('username','password'))?no_esc}
                            </span>
                        </#if>
                    </div>
                </#if>

                <div class="elca-field <#if messagesPerField.existsError('password')>elca-field--error</#if>">
                    <label for="password">${msg("password")}</label>
                    <div class="elca-password">
                        <input id="password"
                               name="password"
                               type="password"
                               autocomplete="current-password"
                               <#if usernameHidden??>autofocus</#if>
                               aria-invalid="${messagesPerField.existsError('password')?c}">
                        <button class="elca-password-toggle"
                                type="button"
                                data-elca-password-toggle
                                data-target="password"
                                data-show-label="${msg('showPassword')}"
                                data-hide-label="${msg('hidePassword')}"
                                aria-label="${msg('showPassword')}"
                                aria-pressed="false">
                            <svg data-elca-eye-show viewBox="0 0 24 24" aria-hidden="true">
                                <path fill="currentColor" d="M12 5c5.5 0 9.5 5.1 9.7 5.3a2.7 2.7 0 0 1 0 3.4C21.5 13.9 17.5 19 12 19S2.5 13.9 2.3 13.7a2.7 2.7 0 0 1 0-3.4C2.5 10.1 6.5 5 12 5Zm0 2c-4.3 0-7.7 3.9-8.1 4.5a.7.7 0 0 0 0 1C4.3 13.1 7.7 17 12 17s7.7-3.9 8.1-4.5a.7.7 0 0 0 0-1C19.7 10.9 16.3 7 12 7Zm0 2.2a2.8 2.8 0 1 1 0 5.6 2.8 2.8 0 0 1 0-5.6Z"/>
                            </svg>
                            <svg data-elca-eye-hide viewBox="0 0 24 24" aria-hidden="true" hidden>
                                <path fill="currentColor" d="m3.3 2 18.7 18.7-1.3 1.3-3.2-3.2A11 11 0 0 1 12 20C6.5 20 2.5 14.9 2.3 14.7a2.7 2.7 0 0 1 0-3.4A18 18 0 0 1 5 8.5L2 5.3 3.3 2Zm3.1 7.9a16 16 0 0 0-2.5 2.6.7.7 0 0 0 0 1C4.3 14.1 7.7 18 12 18c1.5 0 2.8-.4 4-1l-1.7-1.7a4 4 0 0 1-5.6-5.6L6.4 9.9ZM12 6c5.5 0 9.5 5.1 9.7 5.3a2.7 2.7 0 0 1 .2 3.1l-1.5-1.5a.7.7 0 0 0-.3-.4C19.7 11.9 16.3 8 12 8c-.6 0-1.1.1-1.6.2L8.8 6.6c1-.4 2-.6 3.2-.6Z"/>
                            </svg>
                        </button>
                    </div>
                </div>

                <div class="elca-login-options">
                    <#if realm.rememberMe && !usernameHidden??>
                        <label class="elca-checkbox" for="rememberMe">
                            <input id="rememberMe" name="rememberMe" type="checkbox" <#if login.rememberMe??>checked</#if>>
                            <span>${msg("rememberMe")}</span>
                        </label>
                    <#else>
                        <span></span>
                    </#if>

                    <#if realm.resetPasswordAllowed>
                        <a class="elca-touch-link" href="${url.loginResetCredentialsUrl}">${msg("doForgotPassword")}</a>
                    </#if>
                </div>

                <input type="hidden" name="credentialId" <#if auth.selectedCredential?has_content>value="${auth.selectedCredential}"</#if>>
                <button id="kc-login" name="login" type="submit" class="elca-button elca-button--primary">
                    ${msg("doLogIn")}
                </button>
            </form>
        </#if>

    <#elseif section = "socialProviders">
        <#if realm.password && social.providers?? && social.providers?has_content>
            <div class="elca-divider"><span>${msg("elcaOr")}</span></div>
            <div class="elca-social-providers">
                <#list social.providers as provider>
                    <a id="social-${provider.alias}"
                       class="elca-button elca-button--outline"
                       href="${provider.loginUrl}">
                        <#if provider.alias?lower_case == "google">
                            <svg class="elca-google-icon" viewBox="0 0 24 24" aria-hidden="true">
                                <path fill="#4285F4" d="M23.5 12.3c0-.8-.1-1.6-.2-2.3H12v4.5h6.4a5.5 5.5 0 0 1-2.4 3.6V21h3.9c2.3-2.1 3.6-5.2 3.6-8.7Z"/>
                                <path fill="#34A853" d="M12 24c3.2 0 5.9-1.1 7.9-3l-3.9-2.9c-1.1.7-2.5 1.2-4 1.2-3.1 0-5.7-2.1-6.7-4.9h-4v3C3.3 21.3 7.3 24 12 24Z"/>
                                <path fill="#FBBC05" d="M5.3 14.4A7.2 7.2 0 0 1 4.9 12c0-.8.1-1.6.4-2.4v-3h-4A12 12 0 0 0 0 12c0 1.9.5 3.8 1.3 5.4l4-3Z"/>
                                <path fill="#EA4335" d="M12 4.8c1.7 0 3.3.6 4.6 1.8L20 3.2A11.5 11.5 0 0 0 12 0C7.3 0 3.3 2.7 1.3 6.6l4 3c1-2.8 3.6-4.8 6.7-4.8Z"/>
                            </svg>
                            ${msg("elcaContinueWithGoogle")}
                        <#else>
                            ${msg("identity-provider-login-label", provider.displayName)}
                        </#if>
                    </a>
                </#list>
            </div>
        </#if>

    <#elseif section = "info">
        <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
            <span>${msg("noAccount")} <a href="${url.registrationUrl}">${msg("doRegister")}</a></span>
        </#if>
    </#if>
</@layout.registrationLayout>
