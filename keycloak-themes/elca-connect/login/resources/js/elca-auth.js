(() => {
    "use strict";

    const initializePasswordToggles = () => {
        document.querySelectorAll("[data-elca-password-toggle]").forEach((button) => {
            const input = document.getElementById(button.dataset.target || "");
            if (!input) return;

            button.addEventListener("click", () => {
                const willShow = input.type === "password";
                input.type = willShow ? "text" : "password";
                button.setAttribute("aria-pressed", String(willShow));
                button.setAttribute(
                    "aria-label",
                    willShow
                        ? button.dataset.hideLabel || "Ẩn mật khẩu"
                        : button.dataset.showLabel || "Hiện mật khẩu"
                );

                button.querySelector("[data-elca-eye-show]")?.toggleAttribute("hidden", willShow);
                button.querySelector("[data-elca-eye-hide]")?.toggleAttribute("hidden", !willShow);
                input.focus({ preventScroll: true });
            });
        });
    };

    const initializeFormSubmission = () => {
        document.querySelectorAll("form[data-elca-auth-form]").forEach((form) => {
            let submitting = false;

            form.addEventListener("submit", (event) => {
                const submitter = event.submitter;
                if (submitter?.dataset.elcaSecondaryAction === "true") return;

                if (submitting) {
                    event.preventDefault();
                    return;
                }

                if (!form.checkValidity()) return;
                submitting = true;

                const submitButton = submitter || form.querySelector('[type="submit"]');
                if (!submitButton) return;

                const loadingText = form.dataset.loadingText || "Đang xử lý…";
                submitButton.setAttribute("aria-busy", "true");
                submitButton.classList.add("elca-button--loading");

                if (submitButton instanceof HTMLInputElement) {
                    submitButton.dataset.originalValue = submitButton.value;
                    submitButton.value = loadingText;
                } else {
                    submitButton.dataset.originalText = submitButton.textContent || "";
                    submitButton.textContent = loadingText;
                }

                window.requestAnimationFrame(() => {
                    submitButton.disabled = true;
                });
            });
        });
    };

    const initializeOtpInputs = () => {
        document.querySelectorAll("[data-elca-otp]").forEach((input) => {
            input.addEventListener("input", () => {
                input.value = input.value.replace(/\D/g, "").slice(0, 8);
                const mirror = document.getElementById(input.dataset.mirror || "");
                if (mirror) mirror.value = input.value;
            });
        });
    };

    const initializeLocaleSelect = () => {
        const select = document.getElementById("elca-locale-select");
        select?.addEventListener("change", () => {
            if (select.value) window.location.assign(select.value);
        });
    };

    const initialize = () => {
        initializePasswordToggles();
        initializeFormSubmission();
        initializeOtpInputs();
        initializeLocaleSelect();
    };

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initialize, { once: true });
    } else {
        initialize();
    }
})();
