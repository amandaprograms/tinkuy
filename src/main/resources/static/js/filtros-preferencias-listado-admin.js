document.addEventListener("DOMContentLoaded", function () {

    let CLAVE_ESTADISTICAS = "tinkuy.panel.estadisticas.oculto";
    let CLAVE_FILTROS = "tinkuy.panel.filtros.oculto";
    let CLAVE_FILTROS_VALORES = "tinkuy.filtros.animales";
    let CLAVE_ULTIMA_BUSQUEDA = "tinkuy.animales.ultimaBusqueda";

    let tablaInicializada = false;
    let filtrosPreparados = false;

    function mostrarTablaSiEstaPreparada() {
        let listaParaMostrar = false;

        if (tablaInicializada && filtrosPreparados) {
            listaParaMostrar = true;
        }

        if (listaParaMostrar) {
            document.documentElement.classList.remove("ocultar-tabla-filtros-init");
        }
    }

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

    let tieneStorage = storageDisponible();

    function leerEstado(clave) {
        let valor = "";

        if (tieneStorage) {
            try {
                let leido = localStorage.getItem(clave);

                if (leido !== null) {
                    valor = leido;
                }
            } catch (error) {
                valor = "";
            }
        }

        return valor;
    }

    function guardarEstado(clave, valor) {
        if (tieneStorage) {
            try {
                localStorage.setItem(clave, valor);
            } catch (error) {
            }
        }
    }

    function eliminarEstado(clave) {
        if (tieneStorage) {
            try {
                localStorage.removeItem(clave);
            } catch (error) {
            }
        }
    }

    function esUrlListadoAnimales(url) {
        let urlValidada = false;

        try {
            let direccion = new URL(url, window.location.origin);

            if (direccion.origin === window.location.origin) {
                let ruta = direccion.pathname;
                let coincideRuta = false;

                if (ruta.endsWith("/animal/")) {
                    coincideRuta = true;
                }

                if (ruta.endsWith("/animal")) {
                    coincideRuta = true;
                }

                if (ruta.endsWith("/animal/filtros")) {
                    coincideRuta = true;
                }

                if (ruta.endsWith("/animal/sinfiltros")) {
                    coincideRuta = true;
                }

                if (coincideRuta) {
                    urlValidada = true;
                }
            }
        } catch (error) {
            urlValidada = false;
        }

        return urlValidada;
    }

    function esRutaRaizListadoAdmin(pathname) {
        let esRaiz = false;

        if (pathname.endsWith("/animal/")) {
            esRaiz = true;
        }

        if (pathname.endsWith("/animal")) {
            esRaiz = true;
        }

        return esRaiz;
    }

    function obtenerUrlActual() {
        let rutaActual = window.location.pathname;
        let queryActual = window.location.search;
        let urlActual = rutaActual + queryActual;

        return urlActual;
    }

    function guardarUrlActual() {
        let urlActual = obtenerUrlActual();

        if (esUrlListadoAnimales(urlActual)) {
            guardarEstado(CLAVE_ULTIMA_BUSQUEDA, urlActual);
        }
    }

    function construirUrlEnvioFormulario(formulario) {
        let urlConstruida = "";

        if (formulario) {
            let accion = formulario.getAttribute("action");
            let urlBase = new URL(accion, window.location.origin);
            let datosFormulario = new FormData(formulario);
            let parametros = new URLSearchParams();

            datosFormulario.forEach(function (valor, clave) {
                if (valor !== null && String(valor) !== "") {
                    parametros.append(clave, String(valor));
                }
            });

            let cadenaParametros = parametros.toString();

            if (cadenaParametros !== "") {
                urlBase.search = cadenaParametros;
            } else {
                urlBase.search = "";
            }

            urlConstruida = urlBase.pathname + urlBase.search;
        }

        return urlConstruida;
    }

    function recuperarUltimaBusqueda() {
        let urlGuardada = leerEstado(CLAVE_ULTIMA_BUSQUEDA);
        let urlActual = obtenerUrlActual();
        let direccionActual = new URL(urlActual, window.location.origin);
        let redirigido = false;
        let puedeRedirigir = false;

        if (urlGuardada !== "" && esUrlListadoAnimales(urlGuardada)) {
            if (esRutaRaizListadoAdmin(direccionActual.pathname)) {
                if (urlGuardada !== urlActual) {
                    puedeRedirigir = true;
                }
            }
        }

        if (puedeRedirigir) {
            window.location.replace(urlGuardada);
            redirigido = true;
        }

        if (!redirigido) {
            guardarUrlActual();
        }

        return redirigido;
    }

    function resolverEstadoOcultoPanel(claveStorage, ocultoPorDefecto) {
        let valorGuardado = leerEstado(claveStorage);
        let oculto = ocultoPorDefecto;

        if (valorGuardado === "true") {
            oculto = true;
        } else if (valorGuardado === "false") {
            oculto = false;
        }

        return oculto;
    }

    function aplicarEstadoPanel(config) {
        let panel = config.panel;
        let oculto = config.oculto;
        let iconoAbierto = config.iconoVisibleCuandoAbierto;
        let iconoCerrado = config.iconoVisibleCuandoCerrado;

        if (panel) {
            panel.classList.toggle("d-none", oculto);

            if (iconoAbierto) {
                iconoAbierto.classList.toggle("d-none", oculto);
            }

            if (iconoCerrado) {
                iconoCerrado.classList.toggle("d-none", !oculto);
            }
        }
    }

    function configurarPanel(config) {
        let boton = document.getElementById(config.botonId);
        let panel = document.getElementById(config.panelId);
        let panelConfigurado = false;

        if (boton && panel) {
            let iconoAbierto = document.getElementById(config.iconoAbiertoId);
            let iconoCerrado = document.getElementById(config.iconoCerradoId);
            let oculto = resolverEstadoOcultoPanel(config.claveStorage, config.ocultoPorDefecto);

            aplicarEstadoPanel({
                panel: panel,
                oculto: oculto,
                iconoVisibleCuandoAbierto: iconoAbierto,
                iconoVisibleCuandoCerrado: iconoCerrado
            });

            for (let item of config.clasesInicialesALimpiar) {
                if (item.elemento && item.clase) {
                    item.elemento.classList.remove(item.clase);
                }
            }

            boton.addEventListener("click", function () {
                let nuevoEstadoOculto = !panel.classList.contains("d-none");

                aplicarEstadoPanel({
                    panel: panel,
                    oculto: nuevoEstadoOculto,
                    iconoVisibleCuandoAbierto: iconoAbierto,
                    iconoVisibleCuandoCerrado: iconoCerrado
                });

                guardarEstado(config.claveStorage, String(nuevoEstadoOculto));
            });

            panelConfigurado = true;
        }

        return panelConfigurado;
    }

    function sincronizarPanelFiltrosGuardado() {
        let panel = document.getElementById("panelFiltros");

        if (panel) {
            let oculto = resolverEstadoOcultoPanel(CLAVE_FILTROS, true);

            aplicarEstadoPanel({
                panel: panel,
                oculto: oculto,
                iconoVisibleCuandoAbierto: document.getElementById("iconoFiltrosPlegar"),
                iconoVisibleCuandoCerrado: document.getElementById("iconoFiltrosDesplegar")
            });
        }
    }

    function actualizarIndicadorFiltro(campo) {
        if (campo.type === "checkbox") {
            if (campo.checked) {
                campo.classList.add("filtro-activo");
            } else {
                campo.classList.remove("filtro-activo");
            }
        } else {
            if (campo.value !== "") {
                campo.classList.add("filtro-activo");
            } else {
                campo.classList.remove("filtro-activo");
            }
        }
    }

    function actualizarBotonFiltros() {
        let botonFiltros = document.getElementById("btnToggleFiltros");
        let contadorFiltros = document.getElementById("contadorFiltros");

        if (botonFiltros && contadorFiltros) {
            let camposActivos = document.querySelectorAll(
                "#especie.filtro-activo, " +
                "#edad.filtro-activo, " +
                "#sexo.filtro-activo, " +
                "#tamano.filtro-activo, " +
                "#esterilizado.filtro-activo, " +
                "#situacion.filtro-activo, " +
                "#estado.filtro-activo, " +
                "#ppp.filtro-activo, " +
                "#urgente.filtro-activo"
            );

            let cantidadFiltros = camposActivos.length;

            contadorFiltros.textContent = cantidadFiltros;

            if (cantidadFiltros > 0) {
                botonFiltros.classList.add("btn-filtros-activos");
                contadorFiltros.classList.remove("d-none");
            } else {
                botonFiltros.classList.remove("btn-filtros-activos");
                contadorFiltros.classList.add("d-none");
            }
        }
    }

    function inicializarIndicadoresFiltros() {
        let selectoresFiltros = [
            "#especie",
            "#edad",
            "#sexo",
            "#tamano",
            "#esterilizado",
            "#situacion",
            "#estado",
            "#ppp",
            "#urgente"
        ];

        for (let i = 0; i < selectoresFiltros.length; i++) {
            let campo = document.querySelector(selectoresFiltros[i]);

            if (campo) {
                actualizarIndicadorFiltro(campo);
            }
        }

        actualizarBotonFiltros();
    }

    function configurarFiltroPPP() {
        let campoEspecie = document.getElementById("especie");
        let campoPPP = document.getElementById("ppp");

        if (campoEspecie && campoPPP) {
            function actualizarEstadoPPP() {
                let opcionSeleccionada = campoEspecie.options[campoEspecie.selectedIndex];
                let nombreEspecie = "";
                let noEsPerro = false;

                if (opcionSeleccionada) {
                    nombreEspecie = opcionSeleccionada.text.trim();
                }

                if (campoEspecie.value !== "") {
                    if (nombreEspecie.toLowerCase() !== "perro") {
                        noEsPerro = true;
                    }
                }

                if (noEsPerro) {
                    campoPPP.value = "";
                    campoPPP.disabled = true;
                    campoPPP.classList.remove("filtro-activo");
                } else {
                    campoPPP.disabled = false;
                }
            }

            actualizarEstadoPPP();

            if (!campoEspecie.dataset.pppListenerAttached) {
                campoEspecie.addEventListener("change", actualizarEstadoPPP);
                campoEspecie.dataset.pppListenerAttached = "true";
            }
        }
    }

    function inicializarPersistenciaFiltros() {
        let panel = document.getElementById("panelFiltros");
        let formulario = null;
        let vaARedirigir = false;

        if (panel) {
            formulario = panel.closest("form");
        }

        if (formulario) {
            let camposFiltros = [
                "#especie",
                "#edad",
                "#sexo",
                "#tamano",
                "#esterilizado",
                "#situacion",
                "#estado",
                "#ppp",
                "#urgente"
            ];

            let camposDisponibles = true;

            for (let selector of camposFiltros) {
                if (!formulario.querySelector(selector)) {
                    camposDisponibles = false;
                }
            }

            if (camposDisponibles) {
                vaARedirigir = recuperarUltimaBusqueda();
            }
        }

        if (!vaARedirigir) {
            filtrosPreparados = true;
            mostrarTablaSiEstaPreparada();
        }

        return vaARedirigir;
    }

    configurarPanel({
        botonId: "btnToggleEstadisticas",
        panelId: "seccionEstadisticas",
        iconoAbiertoId: "iconoEstadisticasOcultar",
        iconoCerradoId: "iconoEstadisticasMostrar",
        claveStorage: CLAVE_ESTADISTICAS,
        ocultoPorDefecto: false,
        clasesInicialesALimpiar: [
            {
                elemento: document.documentElement,
                clase: "ocultar-estadisticas-init"
            }
        ]
    });

    let panelFiltrosConfigurado = configurarPanel({
        botonId: "btnToggleFiltros",
        panelId: "panelFiltros",
        iconoAbiertoId: "iconoFiltrosPlegar",
        iconoCerradoId: "iconoFiltrosDesplegar",
        claveStorage: CLAVE_FILTROS,
        ocultoPorDefecto: true,
        clasesInicialesALimpiar: [
            {
                elemento: document.documentElement,
                clase: "ocultar-filtros-init"
            },
            {
                elemento: document.getElementById("panelFiltros"),
                clase: "filtros-ocultos-init"
            }
        ]
    });

    if (panelFiltrosConfigurado) {
        let panelFiltros = document.getElementById("panelFiltros");
        let formularioFiltros = panelFiltros.closest("form");

        if (formularioFiltros) {
            formularioFiltros.addEventListener("submit", function () {
                let urlEnvio = construirUrlEnvioFormulario(formularioFiltros);

                guardarEstado(CLAVE_FILTROS, "false");

                if (urlEnvio !== "" && esUrlListadoAnimales(urlEnvio)) {
                    guardarEstado(CLAVE_ULTIMA_BUSQUEDA, urlEnvio);
                }
            });
        }

        let enlaceSinFiltros = document.querySelector(
            'a[href*="/sinfiltros"]'
        );

        if (enlaceSinFiltros) {
            enlaceSinFiltros.addEventListener("click", function () {
                guardarEstado(CLAVE_FILTROS, "false");
                eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
                eliminarEstado(CLAVE_FILTROS_VALORES);
            });
        }

        let enlaceReiniciar = document.getElementById("enlaceReiniciarFiltros");

        if (enlaceReiniciar) {
            enlaceReiniciar.addEventListener("click", function () {
                eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
                eliminarEstado(CLAVE_FILTROS_VALORES);
            });
        }
    }

    document.addEventListener("tablaAnimalesInicializada", function () {
        tablaInicializada = true;
        mostrarTablaSiEstaPreparada();
    });

    let vaARedirigir = inicializarPersistenciaFiltros();

    if (!vaARedirigir) {
        let tabla = document.querySelector("#tablaAnimalesAdmin");

        if (tabla && tabla.classList.contains("datatable-init")) {
            tablaInicializada = true;
            mostrarTablaSiEstaPreparada();
        }

        configurarFiltroPPP();
        inicializarIndicadoresFiltros();

        window.addEventListener("pageshow", function (event) {
            let desdeCache = false;

            if (event.persisted) {
                desdeCache = true;
            }

            if (desdeCache) {
                let redirigidoAlVolver = recuperarUltimaBusqueda();

                if (!redirigidoAlVolver) {
                    sincronizarPanelFiltrosGuardado();
                    configurarFiltroPPP();
                    inicializarIndicadoresFiltros();
                }
            }
        });
    }
});