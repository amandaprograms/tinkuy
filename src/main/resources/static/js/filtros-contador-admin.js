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

        if (campo && !campo.disabled) {
            if (campo.type === "checkbox") {
                if (campo.checked) {
                    activo = true;
                }
            } else {
                let valor = "";
                if (campo.value) {
                    valor = campo.value.trim();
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
        let boton = null;
        if (idBoton) {
            boton = document.getElementById(idBoton);
        }
        let contador = null;
        if (idContador) {
            contador = document.getElementById(idContador);
        }
        let cantidad = contarActivos();

        if (contador) {
            contador.textContent = String(cantidad);

            if (cantidad > 0) {
                contador.classList.remove("d-none");
            } else {
                contador.classList.add("d-none");
            }
        }

        if (boton) {
            if (cantidad > 0) {
                boton.classList.add("btn-filtros-activos");
            } else {
                boton.classList.remove("btn-filtros-activos");
            }
        }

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

        return actualizarContador();
    }

    function inicializar() {
        return refrescarTodo();
    }

    return {
        inicializar: inicializar,
        refrescarTodo: refrescarTodo,
        actualizarCampo: actualizarCampo,
        actualizarContador: actualizarContador,
        obtenerCampos: obtenerCampos
    };
}