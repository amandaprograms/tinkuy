document.addEventListener("DOMContentLoaded", function () {

    let formulario = document.getElementById("formularioNuevoAnimal");

    let urgente = document.getElementById("urgente");
    let motivoUrgencia = document.getElementById("motivoUrgencia");

    let campoFechaNacimiento = document.getElementById("fechaNacimientoVisible");
    let fechaNacimiento = document.getElementById("fechaNacimiento");

    let camposObligatorios = [
        {
            campo: document.getElementById("especie"),
            idError: "errorEspecie",
            mensaje: "Debes seleccionar una especie"
        },
        {
            campo: document.getElementById("raza"),
            idError: "errorRaza",
            mensaje: "Debes seleccionar una raza"
        },
        {
            campo: document.getElementById("sexo"),
            idError: "errorSexo",
            mensaje: "Debes indicar el sexo del animal"
        },
        {
            campo: document.getElementById("tamano"),
            idError: "errorTamano",
            mensaje: "Debes indicar el tamaño del animal"
        }
    ];

    function obtenerValorRecortado(campo) {
        let valorRecortado = "";

        if (campo && campo.value) {
            valorRecortado = campo.value.trim();
        }

        return valorRecortado;
    }

    function mostrarError(campo, idError, mensaje) {

        if (campo) {
            let contenedorError = document.getElementById(idError);

            campo.classList.add("campo-error");

            if (contenedorError === null) {
                contenedorError = document.createElement("div");
                contenedorError.id = idError;
                contenedorError.classList.add("mensaje-error-campo");
                campo.insertAdjacentElement("afterend", contenedorError);
            }

            contenedorError.textContent = mensaje;
        }
    }

    function limpiarError(campo, idError) {

        if (campo) {
            campo.classList.remove("campo-error");
        }

        let contenedorError = document.getElementById(idError);

        if (contenedorError !== null) {
            contenedorError.textContent = "";
        }
    }

    function validarCampo(campoObligatorio) {

        let valido = true;

        if (campoObligatorio && campoObligatorio.campo) {
            let campo = campoObligatorio.campo;
            let valor = obtenerValorRecortado(campo);

            if (valor === "") {
                mostrarError(
                    campo,
                    campoObligatorio.idError,
                    campoObligatorio.mensaje
                );
                valido = false;
            } else {
                limpiarError(campo, campoObligatorio.idError);
            }
        }

        return valido;
    }

    function validarMotivoUrgencia() {

        let valido = true;

        if (urgente !== null && motivoUrgencia !== null) {
            if (urgente.checked && motivoUrgencia.value === "") {
                mostrarError(
                    motivoUrgencia,
                    "errorMotivoUrgencia",
                    "Debes seleccionar un motivo de urgencia"
                );
                valido = false;
            } else {
                limpiarError(motivoUrgencia, "errorMotivoUrgencia");
            }
        }

        return valido;
    }

    function validarFechaNacimiento() {

        let valido = true;

        if (campoFechaNacimiento !== null && fechaNacimiento !== null) {
            let valor = obtenerValorRecortado(campoFechaNacimiento);

            if (valor === "") {
                limpiarError(campoFechaNacimiento, "errorFechaNacimiento");
                campoFechaNacimiento.removeAttribute("aria-invalid");
            } else if (fechaNacimiento.value === "") {
                mostrarError(
                    campoFechaNacimiento,
                    "errorFechaNacimiento",
                    "Introduce una fecha válida no posterior a hoy"
                );
                campoFechaNacimiento.setAttribute("aria-invalid", "true");
                valido = false;
            } else {
                limpiarError(campoFechaNacimiento, "errorFechaNacimiento");
                campoFechaNacimiento.removeAttribute("aria-invalid");
            }
        }

        return valido;
    }

    for (let i = 0; i < camposObligatorios.length; i++) {

        let campoObligatorio = camposObligatorios[i];

        if (campoObligatorio && campoObligatorio.campo) {
            campoObligatorio.campo.addEventListener("change", function () {
                validarCampo(campoObligatorio);
            });
        }
    }

    if (motivoUrgencia !== null) {
        motivoUrgencia.addEventListener("change", function () {
            validarMotivoUrgencia();
        });
    }

    if (urgente !== null) {
        urgente.addEventListener("change", function () {
            if (!urgente.checked && motivoUrgencia !== null) {
                limpiarError(motivoUrgencia, "errorMotivoUrgencia");
            }
        });
    }

    if (campoFechaNacimiento !== null && fechaNacimiento !== null) {

        fechaNacimiento.addEventListener("change", function () {
            validarFechaNacimiento();
        });

        campoFechaNacimiento.addEventListener("blur", function () {
            validarFechaNacimiento();
        });
    }

    if (formulario !== null) {

        formulario.addEventListener("submit", function (evento) {

            let formularioValido = true;
            let primerCampoInvalido = null;

            function registrarInvalido(campo) {
                formularioValido = false;
                if (primerCampoInvalido === null && campo) {
                    primerCampoInvalido = campo;
                }
            }

            for (let i = 0; i < camposObligatorios.length; i++) {

                let campoObligatorio = camposObligatorios[i];
                let campoValido = validarCampo(campoObligatorio);

                if (!campoValido) {
                    if (campoObligatorio) {
                        registrarInvalido(campoObligatorio.campo);
                    } else {
                        registrarInvalido(null);
                    }
                }
            }

            let motivoValido = validarMotivoUrgencia();
            if (!motivoValido) {
                registrarInvalido(motivoUrgencia);
            }

            let fechaNacimientoValida = validarFechaNacimiento();
            if (!fechaNacimientoValida) {
                registrarInvalido(campoFechaNacimiento);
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