/* Apply saved theme immediately before paint to avoid flash */
(function () {
    try {
        var saved = localStorage.getItem("sms-theme");
        var theme = saved === "light" ? "light" : "dark";
        document.documentElement.setAttribute("data-theme", theme);
    } catch (e) {
        document.documentElement.setAttribute("data-theme", "dark");
    }
})();

document.addEventListener("DOMContentLoaded", function () {
    /* Theme toggle */
    document.querySelectorAll("[data-theme-toggle]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var current = document.documentElement.getAttribute("data-theme") === "light" ? "light" : "dark";
            var next = current === "dark" ? "light" : "dark";
            document.documentElement.setAttribute("data-theme", next);
            try {
                localStorage.setItem("sms-theme", next);
            } catch (e) {
                /* ignore storage restrictions */
            }
        });
    });

    /* Mobile admin sidebar toggle */
    var shell = document.querySelector(".admin-shell");
    if (shell) {
        document.querySelectorAll("[data-sidebar-toggle]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                shell.classList.toggle("sidebar-open");
            });
        });
        document.querySelectorAll("[data-sidebar-close]").forEach(function (el) {
            el.addEventListener("click", function () {
                shell.classList.remove("sidebar-open");
            });
        });
    }

    /* Show/hide password toggle */
    document.querySelectorAll("[data-password-toggle]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var targetId = btn.getAttribute("data-password-toggle");
            var input = document.getElementById(targetId);
            if (!input) return;
            var reveal = input.type === "password";
            input.type = reveal ? "text" : "password";
            btn.setAttribute("aria-label", reveal ? "Hide password" : "Show password");
            btn.setAttribute("aria-pressed", reveal ? "true" : "false");
        });
    });

    /* Live password length hint */
    document.querySelectorAll("[data-password-meter]").forEach(function (input) {
        var hintId = input.getAttribute("data-password-meter");
        var hint = document.getElementById(hintId);
        if (!hint) return;
        var optional = input.hasAttribute("data-password-optional");
        var baseText = hint.textContent;

        function update() {
            var len = input.value.length;
            hint.classList.remove("ok", "warn");
            if (len === 0) {
                hint.textContent = baseText;
            } else if (len < 8) {
                hint.textContent = len + "/8 characters — keep typing.";
                hint.classList.add("warn");
            } else if (len > 72) {
                hint.textContent = len + " characters — maximum is 72.";
                hint.classList.add("warn");
            } else {
                hint.textContent = optional
                    ? len + " characters — will replace current password."
                    : len + " characters — length looks good.";
                hint.classList.add("ok");
            }
        }
        input.addEventListener("input", update);
    });

    /* Delete confirmation modal */
    var modal = document.getElementById("deleteModal");
    if (modal) {
        var form = document.getElementById("deleteModalForm");
        var nameSpan = document.getElementById("deleteModalName");

        function openModal(action, studentName) {
            form.setAttribute("action", action);
            if (nameSpan) nameSpan.textContent = studentName || "this student";
            modal.classList.add("is-open");
            var cancelBtn = modal.querySelector("[data-modal-close]");
            if (cancelBtn) cancelBtn.focus();
        }

        function closeModal() {
            modal.classList.remove("is-open");
        }

        document.querySelectorAll("[data-delete-open]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                openModal(btn.getAttribute("data-delete-url"), btn.getAttribute("data-delete-name"));
            });
        });

        modal.querySelectorAll("[data-modal-close]").forEach(function (btn) {
            btn.addEventListener("click", closeModal);
        });

        modal.addEventListener("click", function (e) {
            if (e.target === modal) closeModal();
        });

        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape" && modal.classList.contains("is-open")) closeModal();
        });
    }

    /* Demo account quick-fill buttons on login page */
    document.querySelectorAll("[data-demo-role]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var role = btn.getAttribute("data-demo-role");
            var user = btn.getAttribute("data-demo-user");
            var pass = btn.getAttribute("data-demo-pass");
            var roleInput = document.querySelector('input[name="role"][value="' + role + '"]');
            var userInput = document.getElementById("username");
            var passInput = document.getElementById("password");
            if (roleInput) roleInput.checked = true;
            if (userInput) userInput.value = user || "";
            if (passInput) passInput.value = pass || "";
        });
    });

    /* Toast auto-dismiss */
    document.querySelectorAll("[data-toast]").forEach(function (toast) {
        function dismiss() {
            toast.classList.add("is-hiding");
            setTimeout(function () {
                if (toast.parentNode) toast.parentNode.removeChild(toast);
            }, 220);
        }
        var closeBtn = toast.querySelector("[data-toast-close]");
        if (closeBtn) closeBtn.addEventListener("click", dismiss);
        setTimeout(dismiss, 5000);
    });
});
