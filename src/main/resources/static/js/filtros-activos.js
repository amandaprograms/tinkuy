document.addEventListener("DOMContentLoaded", function () {
    let seccion = document.getElementById("seccionFiltros");
    if (seccion === null) {
        seccion = document.getElementById("seccionFiltrosUsuarios");
    }
    if (seccion === null) {
        seccion = document.getElementById("seccionFiltrosPersonas");
    }

    if (seccion !== null) {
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
                if (activo) {
                    campo.classList.add("filtro-activo");
                } else {
                    campo.classList.remove("filtro-activo");
                }
            }
        }

        function refrescarCampos() {
            for (let campo of campos) {
                actualizarCampo(campo);
            }
        }

        for (let campoActual of campos) {
            actualizarCampo(campoActual);
            campoActual.addEventListener("change", function () {
                actualizarCampo(campoActual);
            });
            campoActual.addEventListener("input", function () {
                actualizarCampo(campoActual);
            });
        }

        let enlaceReiniciar = document.getElementById("enlaceReiniciarFiltros");
        if (enlaceReiniciar) {
            enlaceReiniciar.addEventListener("click", function () {
                for (let campoLimpiar of campos) {
                    if (campoLimpiar.type === "checkbox") {
                        campoLimpiar.checked = false;
                    } else {
                        campoLimpiar.value = "";
                    }
                    campoLimpiar.classList.remove("filtro-activo");
                }
            });
        }

        window.addEventListener("pageshow", refrescarCampos);
    }
});