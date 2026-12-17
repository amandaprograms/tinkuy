document.addEventListener("DOMContentLoaded", function () {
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

    let rutaActualInicio = window.location.pathname;
    let moduloDetectado = extraerModuloDesdeRuta(rutaActualInicio);
    let nombreModulo = "animal";
    if (moduloDetectado !== "") {
        nombreModulo = moduloDetectado;
    }

    let rutaBase = "/" + nombreModulo;
    let ocultoEstadisticasPorDefecto = false;
    if (nombreModulo === "rol" || nombreModulo === "auditoria") {
        ocultoEstadisticasPorDefecto = true;
    }

    let CLAVE_PANEL_FILTROS = "tinkuy.panel.filtros." + nombreModulo + ".oculto";
    let CLAVE_ESTADISTICAS = "tinkuy.estadisticas." + nombreModulo + ".oculto";
    let CLAVE_FILTROS_VALORES = "tinkuy.filtros." + nombreModulo;
    let CLAVE_ULTIMA_BUSQUEDA = "tinkuy." + nombreModulo + ".ultimaBusqueda";
    let CLAVE_PERSISTIR_FILTROS = "tinkuy." + nombreModulo + ".persistirFiltros";

    let tablaInicializada = false;
    let filtrosPreparados = false;
    let gestorContador = null;

    function obtenerContenedorFiltros() {
        let contenedor = document.getElementById("panelFiltros");
        if (contenedor === null) {
            contenedor = document.getElementById("seccionFiltros");
        }
        if (contenedor === null) {
            contenedor = document.getElementById("seccionFiltrosUsuarios");
        }
        if (contenedor === null) {
            contenedor = document.getElementById("seccionFiltrosPersonas");
        }
        return contenedor;
    }

    function obtenerSeccionCamposFiltros() {
        let seccion = document.getElementById("seccionFiltros");
        if (seccion === null) {
            seccion = document.getElementById("seccionFiltrosUsuarios");
        }
        if (seccion === null) {
            seccion = document.getElementById("seccionFiltrosPersonas");
        }
        if (seccion === null) {
            seccion = document.getElementById("panelFiltros");
        }
        return seccion;
    }

    function obtenerFormularioFiltros() {
        let contenedor = obtenerContenedorFiltros();
        let formulario = null;
        if (contenedor) {
            formulario = contenedor.closest("form");
            if (formulario === null) {
                formulario = contenedor.querySelector("form");
            }
        }
        return formulario;
    }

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
                if (leido !== null && typeof leido === "string") {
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
                localStorage.setItem(clave, String(valor));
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

    eliminarEstado(CLAVE_FILTROS_LEGADA);

    function leerBooleanoEstado(clave, valorPorDefecto) {
        let estado = valorPorDefecto;
        let texto = leerEstado(clave);
        if (texto === "true") {
            estado = true;
        } else if (texto === "false") {
            estado = false;
        } else if (texto !== "") {
            eliminarEstado(clave);
        }
        return estado;
    }

    function estaPersistenciaActiva() {
        let activa = leerBooleanoEstado(CLAVE_PERSISTIR_FILTROS, false);
        return activa;
    }

    function aplicarVisibilidadContador(cantidad, idBoton, idContador) {
        let boton = null;
        if (idBoton) {
            boton = document.getElementById(idBoton);
        }
        let contador = null;
        if (idContador) {
            contador = document.getElementById(idContador);
        }
        let mostrar = false;
        if (cantidad > 0) {
            mostrar = true;
        }
        if (contador) {
            contador.textContent = String(cantidad);
            if (mostrar) {
                contador.classList.remove("d-none");
            } else {
                contador.classList.add("d-none");
            }
        }
        if (boton) {
            if (mostrar) {
                boton.classList.add("btn-filtros-activos");
            } else {
                boton.classList.remove("btn-filtros-activos");
            }
        }
    }

    function crearGestorContadorFiltros(config) {
        let selectorPanel = config.selectorPanel;
        let selectorCampos = config.selectorCampos;
        let idBoton = config.idBoton;
        let idContador = config.idContador;
        let onCambio = config.onCambio;

        function obtenerPanel() {
            let panel = document.querySelector(selectorPanel);
            return panel;
        }

        function obtenerCampos() {
            let panel = obtenerPanel();
            let campos = [];
            if (panel) {
                let encontrados = panel.querySelectorAll(selectorCampos);
                let i = 0;
                while (i < encontrados.length) {
                    campos.push(encontrados[i]);
                    i = i + 1;
                }
            }
            return campos;
        }

        function esCampoActivo(campo) {
            let activo = false;
            if (campo && campo.disabled === false) {
                if (campo.type === "checkbox") {
                    if (campo.checked) {
                        activo = true;
                    }
                } else {
                    let valor = "";
                    if (campo.value) {
                        valor = String(campo.value).trim();
                    }
                    if (valor !== "") {
                        activo = true;
                    }
                }
            }
            return activo;
        }

        function actualizarCampo(campo) {
            if (campo) {
                if (esCampoActivo(campo)) {
                    campo.classList.add("filtro-activo");
                } else {
                    campo.classList.remove("filtro-activo");
                }
            }
        }

        function contarActivos() {
            let campos = obtenerCampos();
            let total = 0;
            let i = 0;
            while (i < campos.length) {
                let campo = campos[i];
                if (esCampoActivo(campo)) {
                    campo.classList.add("filtro-activo");
                    total = total + 1;
                } else {
                    campo.classList.remove("filtro-activo");
                }
                i = i + 1;
            }
            return total;
        }

        function actualizarContador() {
            let cantidad = contarActivos();
            aplicarVisibilidadContador(cantidad, idBoton, idContador);

            if (typeof onCambio === "function") {
                onCambio(cantidad);
            }

            return cantidad;
        }

        function refrescarTodo() {
            let campos = obtenerCampos();
            let i = 0;
            while (i < campos.length) {
                actualizarCampo(campos[i]);
                i = i + 1;
            }
            let resultado = actualizarContador();
            return resultado;
        }

        function inicializar() {
            let resultado = refrescarTodo();
            return resultado;
        }

        return {
            inicializar: inicializar,
            refrescarTodo: refrescarTodo,
            actualizarCampo: actualizarCampo,
            actualizarContador: actualizarContador,
            obtenerCampos: obtenerCampos
        };
    }

    function esUrlListadoModulo(url) {
        let urlValidada = false;
        try {
            let direccion = new URL(url, window.location.origin);
            if (direccion.origin === window.location.origin) {
                let ruta = direccion.pathname;
                let coincideRuta = false;
                if (ruta.endsWith(rutaBase + "/")) {
                    coincideRuta = true;
                }
                if (ruta.endsWith(rutaBase)) {
                    coincideRuta = true;
                }
                if (ruta.endsWith(rutaBase + "/filtros")) {
                    coincideRuta = true;
                }
                if (ruta.endsWith(rutaBase + "/sinfiltros")) {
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
        if (pathname.endsWith(rutaBase + "/")) {
            esRaiz = true;
        }
        if (pathname.endsWith(rutaBase)) {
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
        if (estaPersistenciaActiva() && esUrlListadoModulo(urlActual)) {
            guardarEstado(CLAVE_ULTIMA_BUSQUEDA, urlActual);
        }
    }

    function construirUrlEnvioFormulario(formulario) {
        let urlConstruida = "";
        if (formulario) {
            let accion = formulario.getAttribute("action");
            if (accion) {
                let urlBase = new URL(accion, window.location.origin);
                let elementos = formulario.elements;
                let parametros = new URLSearchParams();
                let i = 0;
                while (i < elementos.length) {
                    let campo = elementos[i];
                    let incluirCampo = false;
                    if (campo.name && campo.disabled === false) {
                        if (campo.type === "checkbox" || campo.type === "radio") {
                            if (campo.checked) {
                                incluirCampo = true;
                            }
                        } else {
                            if (campo.value !== null && String(campo.value).trim() !== "") {
                                incluirCampo = true;
                            }
                        }
                    }
                    if (incluirCampo) {
                        parametros.append(campo.name, String(campo.value));
                    }
                    i = i + 1;
                }
                let cadenaParametros = parametros.toString();
                if (cadenaParametros !== "") {
                    urlBase.search = cadenaParametros;
                } else {
                    urlBase.search = "";
                }
                urlConstruida = urlBase.pathname + urlBase.search;
            }
        }
        return urlConstruida;
    }

    function prepararFiltrosYUrl(persistenciaActivaOverride) {
        let formulario = obtenerFormularioFiltros();
        let urlObjetivo = obtenerUrlActual();
        let persistenciaActiva = estaPersistenciaActiva();
        if (typeof persistenciaActivaOverride === "boolean") {
            persistenciaActiva = persistenciaActivaOverride;
        }
        if (formulario) {
            let urlConstruida = construirUrlEnvioFormulario(formulario);
            if (urlConstruida !== "") {
                urlObjetivo = urlConstruida;
            }
        }
        if (gestorContador !== null) {
            gestorContador.refrescarTodo();
        }
        if (persistenciaActiva) {
            if (urlObjetivo !== "" && esUrlListadoModulo(urlObjetivo)) {
                guardarEstado(CLAVE_ULTIMA_BUSQUEDA, urlObjetivo);
            }
        } else {
            eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
            eliminarEstado(CLAVE_FILTROS_VALORES);
        }
        return urlObjetivo;
    }

    function recuperarUltimaBusqueda() {
        let redirigido = false;
        if (estaPersistenciaActiva() === false) {
            eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
            eliminarEstado(CLAVE_FILTROS_VALORES);
        } else {
            let urlGuardada = leerEstado(CLAVE_ULTIMA_BUSQUEDA);
            let urlActual = obtenerUrlActual();
            let direccionActual = new URL(urlActual, window.location.origin);
            let puedeRedirigir = false;
            if (urlGuardada !== "") {
                if (esUrlListadoModulo(urlGuardada) === false) {
                    eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
                } else if (esRutaRaizListadoAdmin(direccionActual.pathname)) {
                    if (urlGuardada !== urlActual) {
                        puedeRedirigir = true;
                    }
                }
            }
            if (puedeRedirigir) {
                window.location.replace(urlGuardada);
                redirigido = true;
            }
        }
        if (redirigido === false) {
            guardarUrlActual();
        }
        return redirigido;
    }

    function resolverEstadoOcultoPanel(claveStorage, ocultoPorDefecto) {
        let oculto = leerBooleanoEstado(claveStorage, ocultoPorDefecto);
        return oculto;
    }

    function aplicarEstadoPanel(config) {
        let panel = config.panel;
        let oculto = config.oculto;
        let iconoAbierto = config.iconoVisibleCuandoAbierto;
        let iconoCerrado = config.iconoVisibleCuandoCerrado;
        let boton = config.boton;

        if (panel) {
            if (oculto) {
                panel.classList.add("d-none");
            } else {
                panel.classList.remove("d-none");
            }
            if (iconoAbierto) {
                if (oculto) {
                    iconoAbierto.classList.add("d-none");
                } else {
                    iconoAbierto.classList.remove("d-none");
                }
            }
            if (iconoCerrado) {
                if (oculto) {
                    iconoCerrado.classList.remove("d-none");
                } else {
                    iconoCerrado.classList.add("d-none");
                }
            }
            if (boton) {
                if (oculto) {
                    boton.setAttribute("aria-expanded", "false");
                } else {
                    boton.setAttribute("aria-expanded", "true");
                }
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

            let i = 0;
            while (i < config.clasesInicialesALimpiar.length) {
                let item = config.clasesInicialesALimpiar[i];
                if (item.elemento && item.clase) {
                    item.elemento.classList.remove(item.clase);
                }
                i = i + 1;
            }

            aplicarEstadoPanel({
                panel: panel,
                boton: boton,
                oculto: oculto,
                iconoVisibleCuandoAbierto: iconoAbierto,
                iconoVisibleCuandoCerrado: iconoCerrado
            });

            boton.addEventListener("click", function () {
                let estaOcultoAhora = false;
                if (panel.classList.contains("d-none")) {
                    estaOcultoAhora = true;
                }
                let nuevoEstadoOculto = false;
                if (estaOcultoAhora === false) {
                    nuevoEstadoOculto = true;
                }

                aplicarEstadoPanel({
                    panel: panel,
                    boton: boton,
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
        let boton = document.getElementById("btnToggleFiltros");
        if (panel) {
            panel.classList.remove("filtros-ocultos-init");
            document.documentElement.classList.remove("ocultar-filtros-init");
            let oculto = resolverEstadoOcultoPanel(CLAVE_PANEL_FILTROS, true);
            aplicarEstadoPanel({
                panel: panel,
                boton: boton,
                oculto: oculto,
                iconoVisibleCuandoAbierto: document.getElementById("iconoFiltrosPlegar"),
                iconoVisibleCuandoCerrado: document.getElementById("iconoFiltrosDesplegar")
            });
        }
    }

    let seccionParaContador = obtenerSeccionCamposFiltros();
    if (seccionParaContador) {
        let selectorContenedor = "#" + seccionParaContador.id;
        gestorContador = crearGestorContadorFiltros({
            selectorPanel: selectorContenedor,
            selectorCampos: "select.filtros, input.filtros",
            idBoton: "btnToggleFiltros",
            idContador: "contadorFiltros",
            onCambio: function (cantidadActivos) {
                if (estaPersistenciaActiva() && cantidadActivos > 0) {
                    guardarEstado(CLAVE_FILTROS_VALORES, String(cantidadActivos));
                } else {
                    eliminarEstado(CLAVE_FILTROS_VALORES);
                }
            }
        });
    }

    function aplicarEstiloBotonPersistencia(activa) {
        let botonPersistencia = document.getElementById("btnPersistirFiltros");
        if (botonPersistencia) {
            botonPersistencia.setAttribute("aria-pressed", String(activa));
            if (activa) {
                botonPersistencia.classList.remove("color-claro");
                botonPersistencia.classList.add("color-claro-resaltado-suave");
                botonPersistencia.classList.add("active");
            } else {
                botonPersistencia.classList.add("color-claro");
                botonPersistencia.classList.remove("color-claro-resaltado-suave");
                botonPersistencia.classList.remove("active");
            }
        }
    }

    function configurarBotonPersistencia() {
        let botonPersistencia = document.getElementById("btnPersistirFiltros");
        if (botonPersistencia) {
            let estadoInicial = estaPersistenciaActiva();
            aplicarEstiloBotonPersistencia(estadoInicial);

            if (!botonPersistencia.dataset.persistenciaEnlazada) {
                botonPersistencia.addEventListener("click", function () {
                    let estadoActual = estaPersistenciaActiva();
                    let nuevoEstado = false;
                    if (estadoActual === false) {
                        nuevoEstado = true;
                    }
                    guardarEstado(CLAVE_PERSISTIR_FILTROS, String(nuevoEstado));
                    aplicarEstiloBotonPersistencia(nuevoEstado);
                    let urlPreparada = prepararFiltrosYUrl(nuevoEstado);
                    if (nuevoEstado) {
                        guardarEstado(CLAVE_PANEL_FILTROS, "false");
                        let formulario = obtenerFormularioFiltros();
                        if (urlPreparada !== "") {
                            botonPersistencia.classList.add("guardando-filtros");
                            botonPersistencia.disabled = true;
                            if (document.body) {
                                document.body.classList.add("navegando-filtros");
                            }
                            window.setTimeout(function () {
                                window.location.assign(urlPreparada);
                            }, 120);
                        } else if (formulario) {
                            botonPersistencia.classList.add("guardando-filtros");
                            botonPersistencia.disabled = true;
                            if (document.body) {
                                document.body.classList.add("navegando-filtros");
                            }
                            window.setTimeout(function () {
                                formulario.submit();
                            }, 120);
                        }
                    } else {
                        eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
                        eliminarEstado(CLAVE_FILTROS_VALORES);
                    }
                });
                botonPersistencia.dataset.persistenciaEnlazada = "true";
            }
        }
    }

    function limpiarCamposFormularioFiltros() {
        let seccion = obtenerSeccionCamposFiltros();
        if (seccion) {
            let campos = seccion.querySelectorAll("select.filtros, input.filtros");
            let i = 0;
            while (i < campos.length) {
                let campo = campos[i];
                if (campo.type === "checkbox") {
                    campo.checked = false;
                } else {
                    campo.value = "";
                }
                campo.disabled = false;
                campo.classList.remove("filtro-activo");
                i = i + 1;
            }
        }
        if (gestorContador !== null) {
            gestorContador.refrescarTodo();
        }
    }

    function enlazarEventosCamposContador() {
        let seccion = obtenerSeccionCamposFiltros();
        if (seccion && gestorContador !== null) {
            let campos = seccion.querySelectorAll("select.filtros, input.filtros");
            let i = 0;
            while (i < campos.length) {
                let campoActual = campos[i];
                if (!campoActual.dataset.contadorEnlazado) {
                    campoActual.addEventListener("change", function () {
                        gestorContador.actualizarCampo(campoActual);
                    });
                    campoActual.addEventListener("input", function () {
                        gestorContador.actualizarCampo(campoActual);
                    });
                    campoActual.dataset.contadorEnlazado = "true";
                }
                i = i + 1;
            }
        }
    }

    function inicializarIndicadoresFiltros() {
        enlazarEventosCamposContador();
        if (gestorContador !== null) {
            gestorContador.inicializar();
        }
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
                if (gestorContador !== null) {
                    gestorContador.actualizarCampo(campoPPP);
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
        let seccion = obtenerSeccionCamposFiltros();
        let formulario = obtenerFormularioFiltros();
        let vaARedirigir = false;
        if (seccion && formulario) {
            let campos = seccion.querySelectorAll("select.filtros, input.filtros");
            if (campos.length > 0) {
                vaARedirigir = recuperarUltimaBusqueda();
            }
        }
        if (vaARedirigir === false) {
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
        ocultoPorDefecto: ocultoEstadisticasPorDefecto,
        clasesInicialesALimpiar: [
            {
                elemento: document.documentElement,
                clase: "ocultar-estadisticas-init"
            }
        ]
    });

    configurarPanel({
        botonId: "btnToggleFiltros",
        panelId: "panelFiltros",
        iconoAbiertoId: "iconoFiltrosPlegar",
        iconoCerradoId: "iconoFiltrosDesplegar",
        claveStorage: CLAVE_PANEL_FILTROS,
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

    configurarBotonPersistencia();

    let formularioFiltros = obtenerFormularioFiltros();
    if (formularioFiltros) {
        formularioFiltros.addEventListener("submit", function () {
            prepararFiltrosYUrl();
            if (document.getElementById("panelFiltros")) {
                guardarEstado(CLAVE_PANEL_FILTROS, "false");
            }
        });
    }

    let enlaceSinFiltros = document.querySelector('a[href*="/sinfiltros"]');
    if (enlaceSinFiltros) {
        enlaceSinFiltros.addEventListener("click", function () {
            limpiarCamposFormularioFiltros();
            if (document.getElementById("panelFiltros")) {
                guardarEstado(CLAVE_PANEL_FILTROS, "false");
            }
            eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
            eliminarEstado(CLAVE_FILTROS_VALORES);
        });
    }

    let enlaceReiniciar = document.getElementById("enlaceReiniciarFiltros");
    if (enlaceReiniciar === null) {
        enlaceReiniciar = document.querySelector('a[title="Limpiar filtros"], a[title="Reiniciar filtros"]');
    }
    if (enlaceReiniciar) {
        enlaceReiniciar.addEventListener("click", function () {
            limpiarCamposFormularioFiltros();
            eliminarEstado(CLAVE_ULTIMA_BUSQUEDA);
            eliminarEstado(CLAVE_FILTROS_VALORES);
        });
    }

    function marcarTablaInicializada() {
        tablaInicializada = true;
        mostrarTablaSiEstaPreparada();
    }

    document.addEventListener("tablaAnimalesInicializada", marcarTablaInicializada);
    document.addEventListener("tablaPersonasInicializada", marcarTablaInicializada);
    document.addEventListener("tablaAdminInicializada", marcarTablaInicializada);

    let vaARedirigir = inicializarPersistenciaFiltros();
    if (vaARedirigir === false) {
        let tabla = document.querySelector("#tablaAdmin table.datatable-init, table.datatable-init");
        if (tabla) {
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
                if (redirigidoAlVolver === false) {
                    sincronizarPanelFiltrosGuardado();
                    configurarBotonPersistencia();
                    configurarFiltroPPP();
                    inicializarIndicadoresFiltros();
                }
            } else {
                inicializarIndicadoresFiltros();
            }
        });
    }
});