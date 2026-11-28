document.addEventListener("DOMContentLoaded", function () {

    function storageDisponible() {
        let disponible = false;

        try {
            let clavePrueba = "__tinkuy_test__";
            localStorage.setItem(clavePrueba, clavePrueba);
            localStorage.removeItem(clavePrueba);
            disponible = true;
        } catch (error) {
            disponible = false;
        }

        return disponible;
    }

    function leerLocalStorage(clave) {
        let valor = null;

        if (storageDisponible()) {
            try {
                valor = localStorage.getItem(clave);
            } catch (error) {
                valor = null;
            }
        }

        return valor;
    }

    function guardarLocalStorage(clave, valor) {
        if (storageDisponible()) {
            try {
                localStorage.setItem(clave, valor);
            } catch (error) {
                // No se realiza ninguna acción si falla la escritura
            }
        }
    }

    function actualizarIconosPanel(iconoVisible, iconoOculto) {
        if (iconoVisible !== null) {
            iconoVisible.classList.remove("d-none");
        }

        if (iconoOculto !== null) {
            iconoOculto.classList.add("d-none");
        }
    }

    function establecerEstadoPanel(panel, oculto, iconoCuandoVisible, iconoCuandoOculto) {
        if (panel !== null) {
            if (oculto) {
                panel.classList.add("d-none");
                actualizarIconosPanel(iconoCuandoOculto, iconoCuandoVisible);
            } else {
                panel.classList.remove("d-none");
                actualizarIconosPanel(iconoCuandoVisible, iconoCuandoOculto);
            }
        }
    }

    function inicializarEstadisticas() {
        let btnToggleEstadisticas = document.getElementById("btnToggleEstadisticas");
        let seccionEstadisticas = document.getElementById("seccionEstadisticas");
        let iconoOcultar = document.getElementById("iconoEstadisticasOcultar");
        let iconoMostrar = document.getElementById("iconoEstadisticasMostrar");

        if (btnToggleEstadisticas !== null && seccionEstadisticas !== null) {
            let valorGuardado = leerLocalStorage("estadisticasOcultas");
            let estanOcultas = false;

            if (valorGuardado === "true") {
                estanOcultas = true;
            }

            establecerEstadoPanel(
                seccionEstadisticas,
                estanOcultas,
                iconoOcultar,
                iconoMostrar
            );

            if (estanOcultas) {
                document.documentElement.classList.remove("ocultar-estadisticas-init");
            }

            btnToggleEstadisticas.addEventListener("click", function () {
                let estaOcultaAhora = seccionEstadisticas.classList.contains("d-none");

                if (estaOcultaAhora) {
                    establecerEstadoPanel(
                        seccionEstadisticas,
                        false,
                        iconoOcultar,
                        iconoMostrar
                    );
                    guardarLocalStorage("estadisticasOcultas", "false");
                } else {
                    establecerEstadoPanel(
                        seccionEstadisticas,
                        true,
                        iconoOcultar,
                        iconoMostrar
                    );
                    guardarLocalStorage("estadisticasOcultas", "true");
                }
            });
        }
    }

    function inicializarFiltros() {
        let btnToggleFiltros = document.getElementById("btnToggleFiltros");
        let panelFiltros = document.getElementById("panelFiltros");
        let iconoDesplegar = document.getElementById("iconoFiltrosDesplegar");
        let iconoPlegar = document.getElementById("iconoFiltrosPlegar");

        if (btnToggleFiltros !== null && panelFiltros !== null) {
            let valorGuardado = leerLocalStorage("filtrosOcultos");
            let estanOcultos = true;

            if (valorGuardado === "false") {
                estanOcultos = false;
            }

            establecerEstadoPanel(
                panelFiltros,
                estanOcultos,
                iconoPlegar,
                iconoDesplegar
            );

            panelFiltros.classList.remove("filtros-ocultos-init");

            btnToggleFiltros.addEventListener("click", function () {
                let estaOcultoAhora = panelFiltros.classList.contains("d-none");

                if (estaOcultoAhora) {
                    establecerEstadoPanel(
                        panelFiltros,
                        false,
                        iconoPlegar,
                        iconoDesplegar
                    );
                    guardarLocalStorage("filtrosOcultos", "false");
                } else {
                    establecerEstadoPanel(
                        panelFiltros,
                        true,
                        iconoPlegar,
                        iconoDesplegar
                    );
                    guardarLocalStorage("filtrosOcultos", "true");
                }
            });

            let formularioFiltros = panelFiltros.closest("form");

            if (formularioFiltros !== null) {
                formularioFiltros.addEventListener("submit", function () {
                    guardarLocalStorage("filtrosOcultos", "false");
                });
            }

            let enlaceSinFiltros = document.querySelector('a[href*="/animales/sinfiltros"]');

            if (enlaceSinFiltros !== null) {
                enlaceSinFiltros.addEventListener("click", function () {
                    guardarLocalStorage("filtrosOcultos", "false");
                });
            }
        }
    }

    inicializarEstadisticas();
    inicializarFiltros();
});