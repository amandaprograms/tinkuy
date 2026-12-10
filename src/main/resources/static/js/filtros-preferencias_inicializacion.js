(function () {
    let CLAVE_FILTROS_LEGADA = "tinkuy.panel.filtros.oculto";

    function extraerModuloDesdeRuta(ruta) {
        let resultado = "";

        if (ruta) {
            let partes = ruta.split("/");
            let i = 0;

            while (i < partes.length && resultado === "") {
                let segmento = partes[i];
                if (segmento !== "" && segmento !== "admin") {
                    resultado = segmento;
                }
                i = i + 1;
            }
        }

        return resultado;
    }

    function leerStorageSeguro(clave) {
        let valor = null;

        try {
            if (typeof window !== "undefined" && window.localStorage) {
                valor = window.localStorage.getItem(clave);
            }
        } catch (error) {
            valor = null;
        }

        return valor;
    }

    function borrarStorageSeguro(clave) {
        try {
            if (typeof window !== "undefined" && window.localStorage) {
                window.localStorage.removeItem(clave);
            }
        } catch (error) {
        }
    }

    function leerBooleanoSeguro(clave, porDefecto) {
        let resultado = porDefecto;
        let leido = leerStorageSeguro(clave);

        if (leido === "true") {
            resultado = true;
        } else if (leido === "false") {
            resultado = false;
        } else if (leido !== null) {
            borrarStorageSeguro(clave);
        }

        return resultado;
    }

    function esUrlValidaModulo(urlTexto, rutaBase) {
        let valida = false;

        if (typeof urlTexto === "string" && urlTexto !== "") {
            try {
                let parsed = new URL(urlTexto, window.location.origin);

                if (parsed.origin === window.location.origin) {
                    let ruta = parsed.pathname;

                    if (
                        ruta.endsWith(rutaBase + "/") ||
                        ruta.endsWith(rutaBase) ||
                        ruta.endsWith(rutaBase + "/filtros") ||
                        ruta.endsWith(rutaBase + "/sinfiltros")
                    ) {
                        valida = true;
                    }
                }
            } catch (error) {
                valida = false;
            }
        }

        return valida;
    }

    try {
        let rutaActual = window.location.pathname;
        let queryActual = window.location.search;
        let urlActual = rutaActual + queryActual;
        let modulo = extraerModuloDesdeRuta(rutaActual);

        let nombreModulo = "animal";
        let ocultoEstadisticasPorDefecto = false;

        if (modulo !== "") {
            nombreModulo = modulo;
        }

        if (nombreModulo === "rol" || nombreModulo === "auditoria") {
            ocultoEstadisticasPorDefecto = true;
        }

        borrarStorageSeguro(CLAVE_FILTROS_LEGADA);

        let rutaBase = "/" + nombreModulo;
        let clavePersistirFiltros = "tinkuy." + nombreModulo + ".persistirFiltros";
        let claveFiltrosValores = "tinkuy.filtros." + nombreModulo;
        let claveUltimaBusqueda = "tinkuy." + nombreModulo + ".ultimaBusqueda";
        let claveEstadisticasModulo = "tinkuy.estadisticas." + nombreModulo + ".oculto";
        let clavePanelFiltrosModulo = "tinkuy.panel.filtros." + nombreModulo + ".oculto";

        let persistirActivo = leerBooleanoSeguro(clavePersistirFiltros, false);
        let urlGuardada = leerStorageSeguro(claveUltimaBusqueda);
        let esRaizListado = false;

        if (rutaActual.endsWith(rutaBase + "/")) {
            esRaizListado = true;
        }

        if (rutaActual.endsWith(rutaBase)) {
            esRaizListado = true;
        }

        if (!persistirActivo) {
            borrarStorageSeguro(claveUltimaBusqueda);
            borrarStorageSeguro(claveFiltrosValores);
        }

        let debeRedirigir = false;

        if (persistirActivo && esRaizListado && urlGuardada) {
            if (esUrlValidaModulo(urlGuardada, rutaBase) && urlGuardada !== urlActual) {
                debeRedirigir = true;
            } else if (!esUrlValidaModulo(urlGuardada, rutaBase)) {
                borrarStorageSeguro(claveUltimaBusqueda);
            }
        }

        if (debeRedirigir) {
            window.location.replace(urlGuardada);
        } else {
            let root = document.documentElement;
            let ocultarEstadisticas = leerBooleanoSeguro(claveEstadisticasModulo, ocultoEstadisticasPorDefecto);
            let ocultarFiltros = leerBooleanoSeguro(clavePanelFiltrosModulo, true);

            if (ocultarEstadisticas) {
                root.classList.add("ocultar-estadisticas-init");
            }

            if (ocultarFiltros) {
                root.classList.add("ocultar-filtros-init");
            }

            if (persistirActivo && leerStorageSeguro(claveFiltrosValores) !== null) {
                root.classList.add("ocultar-tabla-filtros-init");
            }
        }
    } catch (error) {
    }
})();