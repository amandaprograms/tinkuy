document.addEventListener("DOMContentLoaded", function () {
    const btnVolver = document.getElementById("btnVolver");

    if (btnVolver) {
        btnVolver.addEventListener("click", function (event) {
            event.preventDefault();

            const params = new URLSearchParams(window.location.search);
            const returnUrl = params.get("returnUrl");
            const fallbackUrl = btnVolver.dataset.fallback || btnVolver.getAttribute("href") || "/";
            const referrer = document.referrer;
            const mismoOrigen = referrer && referrer.startsWith(window.location.origin) && referrer !== window.location.href;

            if (returnUrl && returnUrl.startsWith("/")) {
                window.location.href = returnUrl;
            } else if (mismoOrigen && window.history.length > 1) {
                window.history.back();
            } else {
                window.location.href = fallbackUrl;
            }
        });
    }
});