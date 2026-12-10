document.addEventListener("DOMContentLoaded", function () {
    let seccion = document.getElementById("seccionFiltros");
    if (!seccion) {
        seccion = document.getElementById("seccionFiltrosUsuarios");
    }
    if (!seccion) {
        seccion = document.getElementById("seccionFiltrosPersonas");
    }
    if (!seccion) {
        return;
    }

    let campos = seccion.querySelectorAll("select.filtros, input.filtros");

    function actualizarCampo(campo) {
        let activo = false;
        if (campo) {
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
            campo.classList.toggle("filtro-activo", activo);
        }
    }

    function refrescarCampos() {
        let i = 0;
        while (i < campos.length) {
            actualizarCampo(campos[i]);
            i = i + 1;
        }
    }

    let j = 0;
    while (j < campos.length) {
        let campoActual = campos[j];
        actualizarCampo(campoActual);
        campoActual.addEventListener("change", function () {
            actualizarCampo(campoActual);
        });
        campoActual.addEventListener("input", function () {
            actualizarCampo(campoActual);
        });
        j = j + 1;
    }

    let enlaceReiniciar = document.getElementById("enlaceReiniciarFiltros");
    if (enlaceReiniciar) {
        enlaceReiniciar.addEventListener("click", function () {
            let k = 0;
            while (k < campos.length) {
                let campoLimpiar = campos[k];
                if (campoLimpiar.type === "checkbox") {
                    campoLimpiar.checked = false;
                } else {
                    campoLimpiar.value = "";
                }
                campoLimpiar.classList.remove("filtro-activo");
                k = k + 1;
            }
        });
    }

    window.addEventListener("pageshow", refrescarCampos);
});