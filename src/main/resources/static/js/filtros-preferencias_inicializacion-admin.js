(function () {
    const CLAVE_ESTADISTICAS = "tinkuy.panel.estadisticas.oculto";
    const CLAVE_FILTROS = "tinkuy.panel.filtros.oculto";
    const CLAVE_FILTROS_VALORES = "tinkuy.filtros.animales";
    const CLAVE_ULTIMA_BUSQUEDA = "tinkuy.animales.ultimaBusqueda";

    try {
        const urlGuardada = localStorage.getItem(CLAVE_ULTIMA_BUSQUEDA);
        const urlActual = window.location.pathname + window.location.search;

        if (
            urlGuardada &&
            urlGuardada !== urlActual &&
            window.location.pathname.endsWith("/animales/")
        ) {
            window.location.replace(urlGuardada);
        } else {
            if (localStorage.getItem(CLAVE_ESTADISTICAS) === "true") {
                document.documentElement.classList.add("ocultar-estadisticas-init");
            }

            if (localStorage.getItem(CLAVE_FILTROS) !== "false") {
                document.documentElement.classList.add("ocultar-filtros-init");
            }

            if (localStorage.getItem(CLAVE_FILTROS_VALORES) !== null) {
                document.documentElement.classList.add("ocultar-tabla-filtros-init");
            }
        }
    } catch (error) {
        // Sin acceso a localStorage
    }
})();