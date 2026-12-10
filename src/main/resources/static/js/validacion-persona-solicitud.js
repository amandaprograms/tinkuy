document.addEventListener("DOMContentLoaded", function () {

    let formulario = document.getElementById("formularioFichaPersonaSolicitud");
    let tipoDocumentoIdentidad = document.getElementById("tipoDocumentoIdentidad");
    let numeroDocumentoIdentidad = document.getElementById("numeroDocumentoIdentidad");
    let fechaNacimiento = document.getElementById("fechaNacimiento");
    let direccionBasica = document.getElementById("direccionBasica");
    let codigoPostal = document.getElementById("codigoPostal");
    let ciudad = document.getElementById("ciudad");
    let provinciaEstado = document.getElementById("provinciaEstado");
    let paisId = document.getElementById("paisId");

    let camposObligatorios = [
        {
            campo: tipoDocumentoIdentidad,
            idError: "errorTipoDocumentoIdentidad",
            mensaje: "Debes seleccionar el tipo de documento de identidad"
        },
        {
            campo: numeroDocumentoIdentidad,
            idError: "errorNumeroDocumentoIdentidad",
            mensaje: "Debes indicar el número de documento de identidad"
        },
        {
            campo: fechaNacimiento,
            idError: "errorFechaNacimiento",
            mensaje: "Debes indicar la fecha de nacimiento"
        },
        {
            campo: direccionBasica,
            idError: "errorDireccionBasica",
            mensaje: "Debes indicar la dirección básica"
        },
        {
            campo: codigoPostal,
            idError: "errorCodigoPostal",
            mensaje: "Debes indicar el código postal"
        },
        {
            campo: ciudad,
            idError: "errorCiudad",
            mensaje: "Debes indicar la ciudad"
        },
        {
            campo: provinciaEstado,
            idError: "errorProvinciaEstado",
            mensaje: "Debes indicar la provincia o estado"
        },
        {
            campo: paisId,
            idError: "errorPaisId",
            mensaje: "Debes seleccionar un país"
        }
    ];

    function obtenerValorRecortado(campo) {
        let valorRecortado = "";
        if (campo !== null && campo.value) {
            valorRecortado = campo.value.trim();
        }
        return valorRecortado;
    }

    function obtenerFechaActual() {
        let fechaActual = new Date();
        let anio = fechaActual.getFullYear();
        let mes = String(fechaActual.getMonth() + 1).padStart(2, "0");
        let dia = String(fechaActual.getDate()).padStart(2, "0");
        return anio + "-" + mes + "-" + dia;
    }

    function mostrarError(campo, idError, mensaje) {
        if (campo !== null) {
            campo.classList.add("campo-error");
            campo.setAttribute("aria-invalid", "true");
            campo.setAttribute("aria-describedby", idError);

            let contenedorError = document.getElementById(idError);
            if (contenedorError === null) {
                contenedorError = document.createElement("div");
                contenedorError.id = idError;
                contenedorError.classList.add("mensaje-error-campo", "mt-1");
                contenedorError.setAttribute("aria-live", "polite");
                campo.insertAdjacentElement("afterend", contenedorError);
            }

            contenedorError.textContent = mensaje;
            contenedorError.hidden = false;
            contenedorError.classList.remove("d-none");
        }
    }

    function limpiarError(campo, idError) {
        if (campo !== null) {
            campo.classList.remove("campo-error");
            campo.removeAttribute("aria-invalid");
            campo.removeAttribute("aria-describedby");
        }

        let contenedorError = document.getElementById(idError);
        if (contenedorError !== null) {
            contenedorError.remove();
        }
    }

    function validarCampoObligatorio(item) {
        let valido = true;
        if (item !== null && item.campo !== null) {
            let valor = obtenerValorRecortado(item.campo);
            if (valor === "") {
                mostrarError(item.campo, item.idError, item.mensaje);
                valido = false;
            } else {
                limpiarError(item.campo, item.idError);
            }
        }
        return valido;
    }

    function validarFechaNacimiento() {
        let valido = true;
        if (fechaNacimiento !== null) {
            let valor = obtenerValorRecortado(fechaNacimiento);
            if (valor !== "") {
                let hoy = obtenerFechaActual();
                if (valor >= hoy) {
                    mostrarError(
                        fechaNacimiento,
                        "errorFechaNacimiento",
                        "La fecha de nacimiento debe ser una fecha pasada"
                    );
                    valido = false;
                } else {
                    limpiarError(fechaNacimiento, "errorFechaNacimiento");
                }
            }
        }
        return valido;
    }

    function validarLongitudDocumento() {
        let valido = true;
        if (numeroDocumentoIdentidad !== null) {
            let valor = obtenerValorRecortado(numeroDocumentoIdentidad);
            if (valor.length > 10) {
                mostrarError(
                    numeroDocumentoIdentidad,
                    "errorNumeroDocumentoIdentidad",
                    "El número de documento no puede superar los 10 caracteres"
                );
                valido = false;
            }
        }
        return valido;
    }

    for (let i = 0; i < camposObligatorios.length; i++) {
        let item = camposObligatorios[i];
        if (item !== null && item.campo !== null) {
            let eventoNombre = "input";
            if (item.campo.tagName === "SELECT" || item.campo.type === "date") {
                eventoNombre = "change";
            }
            item.campo.addEventListener(eventoNombre, function () {
                validarCampoObligatorio(item);
            });
        }
    }

    if (fechaNacimiento !== null) {
        fechaNacimiento.addEventListener("change", function () {
            let obligatorioValido = validarCampoObligatorio({
                campo: fechaNacimiento,
                idError: "errorFechaNacimiento",
                mensaje: "Debes indicar la fecha de nacimiento"
            });
            if (obligatorioValido) {
                validarFechaNacimiento();
            }
        });
    }

    if (formulario !== null) {
        formulario.addEventListener("submit", function (evento) {
            let formularioValido = true;
            let primerCampoInvalido = null;

            function registrarInvalido(campo) {
                formularioValido = false;
                if (primerCampoInvalido === null && campo !== null) {
                    primerCampoInvalido = campo;
                }
            }

            for (let i = 0; i < camposObligatorios.length; i++) {
                let item = camposObligatorios[i];
                let campoOk = validarCampoObligatorio(item);
                if (!campoOk) {
                    registrarInvalido(item.campo);
                }
            }

            let docOk = validarLongitudDocumento();
            if (!docOk) {
                registrarInvalido(numeroDocumentoIdentidad);
            }

            let fechaOk = validarFechaNacimiento();
            if (!fechaOk) {
                registrarInvalido(fechaNacimiento);
            }

            if (!formularioValido) {
                evento.preventDefault();
                if (primerCampoInvalido !== null) {
                    primerCampoInvalido.focus();
                }
            }
        });
    }
});