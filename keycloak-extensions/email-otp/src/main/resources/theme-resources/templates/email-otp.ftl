<#import "template.ftl" as layout>

<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        Verify your email

    <#elseif section = "form">
        <form id="kc-email-otp-form"
              action="${url.loginAction}"
              method="post">

            <p>
                We sent a 6-digit verification code to
                <strong>${maskedEmail!"your email address"}</strong>.
            </p>

            <#if otpError??>
                <div class="alert alert-error"
                     style="margin-bottom:16px;color:#b91c1c">
                    ${otpError}
                </div>
            </#if>

            <#if otpStatus??>
                <div class="alert alert-success"
                     style="margin-bottom:16px;color:#15803d">
                    ${otpStatus}
                </div>
            </#if>

            <div style="margin-bottom:16px">
                <label for="otp">Verification code</label>

                <input id="otp"
                       name="otp"
                       type="text"
                       inputmode="numeric"
                       autocomplete="one-time-code"
                       pattern="[0-9]{6}"
                       maxlength="6"
                       autofocus
                       style="display:block;width:100%;
                              box-sizing:border-box;
                              margin-top:8px;
                              padding:12px;
                              font-size:24px;
                              letter-spacing:8px;
                              text-align:center"/>
            </div>

            <button type="submit"
                    name="action"
                    value="verify"
                    style="width:100%;padding:12px;
                           margin-bottom:12px">
                Verify email
            </button>

            <button type="submit"
                    name="action"
                    value="resend"
                    formnovalidate
                    style="width:100%;padding:12px">
                Resend code
            </button>

            <#if resendCooldownSeconds?? &&
            resendCooldownSeconds?number gt 0>
                <p style="margin-top:12px;text-align:center">
                    You can request another code in
                    ${resendCooldownSeconds} second(s).
                </p>
            </#if>
        </form>
    </#if>
</@layout.registrationLayout>