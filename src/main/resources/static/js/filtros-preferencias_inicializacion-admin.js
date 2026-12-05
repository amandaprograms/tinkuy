(function () {
    let CLAVE_ESTADISTICAS = "tinkuy.panel.estadisticas.oculto";
    let CLAVE_FILTROS = "tinkuy.panel.filtros.oculto";
    let CLAVE_FILTROS_VALORES = "tinkuy.filtros.animales";
    let CLAVE_ULTIMA_BUSQUEDA = "tinkuy.animales.ultimaBusqueda";

    try {
        let urlGuardada = localStorage.getItem(CLAVE_ULTIMA_BUSQUEDA);
        let rutaActual = window.location.pathname;
        let queryActual = window.location.search;
        let urlActual = rutaActual + queryActual;
        let esRaizListado = false;

        if (rutaActual.endsWith("/animal/")) {
            esRaizListado = true;
        }

        if (rutaActual.endsWith("/animal")) {
            esRaizListado = true;
        }

        let debeRedirigir = false;

        if (urlGuardada && urlGuardada !== urlActual && esRaizListado) {
            debeRedirigir = true;
        }

        if (debeRedirigir) {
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
    }
})();