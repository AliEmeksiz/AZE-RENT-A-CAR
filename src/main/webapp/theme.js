(function () {
    const storageKey = "azeRentacarTheme";

    function applyTheme(theme) {
        const isDark = theme === "dark";
        document.body.classList.toggle("dark-theme", isDark);

        document.querySelectorAll(".theme-toggle").forEach(button => {
            button.innerHTML = isDark
                ? '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="4"></circle><path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41"></path></svg>'
                : '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79Z"></path></svg>';
            button.setAttribute("aria-label", isDark ? "Aydinlik temaya gec" : "Karanlik temaya gec");
            button.setAttribute("aria-pressed", String(isDark));
            button.setAttribute("title", isDark ? "Aydinlik tema" : "Karanlik tema");
        });
    }

    document.addEventListener("DOMContentLoaded", () => {
        applyTheme(localStorage.getItem(storageKey) || "light");

        document.querySelectorAll(".theme-toggle").forEach(button => {
            button.addEventListener("click", () => {
                const nextTheme = document.body.classList.contains("dark-theme") ? "light" : "dark";
                localStorage.setItem(storageKey, nextTheme);
                applyTheme(nextTheme);
            });
        });
    });
})();
