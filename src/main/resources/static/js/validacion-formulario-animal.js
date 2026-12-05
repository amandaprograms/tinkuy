document.addEventListener("DOMContentLoaded", function () {

    let formulario = document.getElementById("formularioNuevoAnimal");

    let urgente = document.getElementById("urgente");
    let motivoUrgencia = document.getElementById("motivoUrgencia");
    let detalleUrgencia = document.getElementById("detalleUrgencia");
    let numeroMicrochip = document.getElementById("numeroMicrochip");

    let tarjetaUrgencia = document.getElementById("tarjetaUrgencia");
    let tituloTarjetaUrgencia = null;

    if (tarjetaUrgencia !== null) {
        tituloTarjetaUrgencia = tarjetaUrgencia.querySelector(".titulo-tarjeta");
    }

    let campoFechaNacimiento = document.getElementById("fechaNacimientoVisible");
    let fechaNacimiento = document.getElementById("fechaNacimiento");

    let fallecido = document.getElementById("fallecido");
    let campoFechaFallecimiento = document.getElementById("fechaFallecimientoVisible");
    let fechaFallecimiento = document.getElementById("fechaFallecimiento");

    let modalFallecimiento = document.getElementById("modalFallecimiento");
    let confirmarFallecimiento = document.getElementById("confirmarFallecimiento");

    let modalBootstrap = null;
    let confirmacionFallecimiento = false;
    let fallecidoInicial = false;

    if (modalFallecimiento !== null && fallecido !== null) {
        modalBootstrap = new bootstrap.Modal(modalFallecimiento);
        if (fallecido.dataset.fallecidoInicial === "true") {
            fallecidoInicial = true;
        }
    }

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

    function registrarLeyendasOriginales() {
        let leyendas = document.querySelectorAll(".leyenda-campo");
        for (let i = 0; i < leyendas.length; i++) {
            let leyenda = leyendas[i];
            if (!leyenda.dataset.textoOriginal) {
                leyenda.dataset.textoOriginal = leyenda.textContent.trim();
            }
        }
    }

    function obtenerLeyendaDeCampo(campo) {
        let leyenda = null;

        if (campo !== null) {
            let contenedorCalendario = campo.closest("[data-calendario]");
            if (contenedorCalendario !== null && contenedorCalendario.nextElementSibling !== null) {
                let siguiente = contenedorCalendario.nextElementSibling;
                if (siguiente.classList.contains("leyenda-campo")) {
                    leyenda = siguiente;
                }
            }

            if (leyenda === null && campo.parentElement !== null) {
                let candidata = campo.parentElement.querySelector(".leyenda-campo");
                if (candidata !== null) {
                    leyenda = candidata;
                }
            }
        }

        return leyenda;
    }

    function restaurarLeyenda(leyenda) {
        if (leyenda !== null) {
            if (leyenda.dataset.textoOriginal) {
                leyenda.textContent = leyenda.dataset.textoOriginal;
            }
            leyenda.classList.remove("texto-acento");
            leyenda.classList.add("texto-suave");
            leyenda.hidden = false;
        }
    }

    function aplicarErrorEnLeyenda(leyenda, mensaje) {
        if (leyenda !== null) {
            if (!leyenda.dataset.textoOriginal) {
                leyenda.dataset.textoOriginal = leyenda.textContent.trim();
            }
            leyenda.textContent = mensaje;
            leyenda.classList.remove("texto-suave");
            leyenda.classList.add("texto-acento");
            leyenda.hidden = false;
        }
    }

    function sincronizarErrorServidorConLeyenda(campo, idError) {
        if (campo !== null) {
            let leyenda = obtenerLeyendaDeCampo(campo);
            let errorServidor = document.getElementById(idError);

            if (leyenda !== null && errorServidor !== null && errorServidor.textContent.trim() !== "") {
                aplicarErrorEnLeyenda(leyenda, errorServidor.textContent.trim());
                errorServidor.classList.add("d-none");
                errorServidor.hidden = true;
            }
        }
    }

    function obtenerValorRecortado(campo) {

        let valorRecortado = "";

        if (campo && campo.value) {
            valorRecortado = campo.value.trim();
        }

        return valorRecortado;
    }

    function actualizarEstiloUrgencia() {

        if (tarjetaUrgencia !== null && tituloTarjetaUrgencia !== null && urgente !== null) {

            if (urgente.checked) {
                tarjetaUrgencia.classList.add("tarjeta-urgente");
                tituloTarjetaUrgencia.classList.add("titulo-tarjeta-urgente");
            } else {
                tarjetaUrgencia.classList.remove("tarjeta-urgente");
                tituloTarjetaUrgencia.classList.remove("titulo-tarjeta-urgente");
            }
        }
    }

    function tieneErrorFormatoFecha(campo) {

        let tieneError = false;

        if (campo !== null) {

            let contenedorCalendario = campo.closest("[data-calendario]");

            if (contenedorCalendario !== null && contenedorCalendario.parentElement !== null) {

                let errorFormato = contenedorCalendario.parentElement.querySelector("#errorFormatoFecha");

                if (
                    errorFormato !== null &&
                    !errorFormato.hidden
                ) {
                    tieneError = true;
                }
            }
        }

        return tieneError;
    }

    function mostrarError(campo, idError, mensaje) {

        if (campo) {

            campo.classList.add("campo-error");

            let leyenda = obtenerLeyendaDeCampo(campo);

            if (leyenda !== null) {
                aplicarErrorEnLeyenda(leyenda, mensaje);
                let contenedorErrorExistente = document.getElementById(idError);
                if (contenedorErrorExistente !== null) {
                    contenedorErrorExistente.remove();
                }
            } else {

                let contenedorError = document.getElementById(idError);

                if (contenedorError === null) {
                    contenedorError = document.createElement("div");
                    contenedorError.id = idError;
                    contenedorError.classList.add("mensaje-error-campo", "mt-1");

                    let contenedorCalendario = campo.closest("[data-calendario]");

                    if (contenedorCalendario !== null && contenedorCalendario.nextElementSibling !== null) {
                        contenedorCalendario.nextElementSibling.insertAdjacentElement("afterend", contenedorError);
                    } else {
                        campo.insertAdjacentElement("afterend", contenedorError);
                    }
                }

                contenedorError.hidden = false;
                contenedorError.textContent = mensaje;
            }
        }
    }

    function limpiarError(campo, idError) {

        if (campo) {
            campo.classList.remove("campo-error");
        }

        let contenedorError = document.getElementById(idError);

        if (contenedorError !== null) {
            contenedorError.remove();
        }

        let leyenda = obtenerLeyendaDeCampo(campo);
        if (leyenda !== null) {
            let mostrarFormatoFecha = false;
            let errorFormato = null;

            if (campo !== null && tieneErrorFormatoFecha(campo)) {
                let contenedorCalendario = campo.closest("[data-calendario]");
                if (contenedorCalendario && contenedorCalendario.parentElement) {
                    errorFormato = contenedorCalendario.parentElement.querySelector("#errorFormatoFecha");
                }
                if (errorFormato !== null && errorFormato.textContent.trim() !== "") {
                    mostrarFormatoFecha = true;
                }
            }

            if (mostrarFormatoFecha) {
                aplicarErrorEnLeyenda(leyenda, errorFormato.textContent.trim());
            } else {
                restaurarLeyenda(leyenda);
            }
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
            let tieneErrorFormato = tieneErrorFormatoFecha(campoFechaNacimiento);

            if (valor !== "" && fechaNacimiento.value === "") {

                if (!tieneErrorFormato) {

                    mostrarError(
                        campoFechaNacimiento,
                        "errorFechaNacimiento",
                        "La fecha de nacimiento no es válida"
                    );
                }

                campoFechaNacimiento.setAttribute("aria-invalid", "true");
                valido = false;

            } else if (fechaNacimiento.value !== "" && fechaNacimiento.value > obtenerFechaActual()) {

                mostrarError(
                    campoFechaNacimiento,
                    "errorFechaNacimiento",
                    "La fecha de nacimiento no puede ser futura"
                );

                campoFechaNacimiento.setAttribute("aria-invalid", "true");
                valido = false;

            } else {

                limpiarError(campoFechaNacimiento, "errorFechaNacimiento");

                if (!tieneErrorFormato) {
                    campoFechaNacimiento.removeAttribute("aria-invalid");
                }
            }
        }

        return valido;
    }

    function obtenerFechaActual() {

        let fechaActual = new Date();
        let anio = fechaActual.getFullYear();
        let mes = String(fechaActual.getMonth() + 1).padStart(2, "0");
        let dia = String(fechaActual.getDate()).padStart(2, "0");

        return anio + "-" + mes + "-" + dia;
    }

    function validarFechaFallecimiento() {

        let valido = true;

        if (
            fallecido !== null &&
            campoFechaFallecimiento !== null &&
            fechaFallecimiento !== null
        ) {

            if (fallecido.checked) {

                let valor = obtenerValorRecortado(campoFechaFallecimiento);
                let fechaNacimientoValor = "";
                let tieneErrorFormato = tieneErrorFormatoFecha(campoFechaFallecimiento);

                if (fechaNacimiento !== null) {
                    fechaNacimientoValor = fechaNacimiento.value;
                }

                if (valor === "") {

                    mostrarError(
                        campoFechaFallecimiento,
                        "errorFechaFallecimiento",
                        "Debes indicar la fecha de fallecimiento"
                    );

                    campoFechaFallecimiento.setAttribute("aria-invalid", "true");
                    valido = false;

                } else if (tieneErrorFormato) {

                    limpiarError(
                        campoFechaFallecimiento,
                        "errorFechaFallecimiento"
                    );

                    valido = false;

                } else if (fechaFallecimiento.value === "") {

                    mostrarError(
                        campoFechaFallecimiento,
                        "errorFechaFallecimiento",
                        "Debes completar una fecha de fallecimiento válida"
                    );

                    campoFechaFallecimiento.setAttribute("aria-invalid", "true");
                    valido = false;

                } else if (fechaFallecimiento.value > obtenerFechaActual()) {

                    mostrarError(
                        campoFechaFallecimiento,
                        "errorFechaFallecimiento",
                        "La fecha de fallecimiento no puede ser futura"
                    );

                    campoFechaFallecimiento.setAttribute("aria-invalid", "true");
                    valido = false;

                } else if (
                    fechaNacimientoValor !== "" &&
                    fechaFallecimiento.value < fechaNacimientoValor
                ) {

                    mostrarError(
                        campoFechaFallecimiento,
                        "errorFechaFallecimiento",
                        "La fecha de fallecimiento no puede ser anterior a la fecha de nacimiento"
                    );

                    campoFechaFallecimiento.setAttribute("aria-invalid", "true");
                    valido = false;

                } else {

                    limpiarError(
                        campoFechaFallecimiento,
                        "errorFechaFallecimiento"
                    );

                    campoFechaFallecimiento.removeAttribute("aria-invalid");
                }

            } else {

                limpiarError(
                    campoFechaFallecimiento,
                    "errorFechaFallecimiento"
                );

                campoFechaFallecimiento.removeAttribute("aria-invalid");
            }
        }

        return valido;
    }

    registrarLeyendasOriginales();
    sincronizarErrorServidorConLeyenda(campoFechaNacimiento, "errorFechaNacimiento");
    sincronizarErrorServidorConLeyenda(campoFechaFallecimiento, "errorFechaFallecimiento");
    sincronizarErrorServidorConLeyenda(numeroMicrochip, "errorNumeroMicrochip");

    if (numeroMicrochip !== null) {
        numeroMicrochip.addEventListener("input", function () {
            limpiarError(numeroMicrochip, "errorNumeroMicrochip");
            numeroMicrochip.removeAttribute("aria-invalid");
        });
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

            actualizarEstiloUrgencia();

            if (!urgente.checked && motivoUrgencia !== null) {
                limpiarError(motivoUrgencia, "errorMotivoUrgencia");
            }
        });

        actualizarEstiloUrgencia();
    }

    if (campoFechaNacimiento !== null) {

        campoFechaNacimiento.addEventListener("input", function () {

            limpiarError(
                campoFechaNacimiento,
                "errorFechaNacimiento"
            );

            if (!tieneErrorFormatoFecha(campoFechaNacimiento)) {
                campoFechaNacimiento.removeAttribute("aria-invalid");
            }
        });

        campoFechaNacimiento.addEventListener("blur", function () {
            validarFechaNacimiento();
        });
    }

    if (fechaNacimiento !== null) {

        fechaNacimiento.addEventListener("change", function () {
            validarFechaNacimiento();
        });
    }

    if (campoFechaFallecimiento !== null) {

        campoFechaFallecimiento.addEventListener("input", function () {

            limpiarError(
                campoFechaFallecimiento,
                "errorFechaFallecimiento"
            );

            if (!tieneErrorFormatoFecha(campoFechaFallecimiento)) {
                campoFechaFallecimiento.removeAttribute("aria-invalid");
            }
        });

        campoFechaFallecimiento.addEventListener("change", function () {
            validarFechaFallecimiento();
        });
    }

    if (fallecido !== null) {

        fallecido.addEventListener("change", function () {

            if (!fallecido.checked && campoFechaFallecimiento !== null) {

                limpiarError(
                    campoFechaFallecimiento,
                    "errorFechaFallecimiento"
                );

                if (!tieneErrorFormatoFecha(campoFechaFallecimiento)) {
                    campoFechaFallecimiento.removeAttribute("aria-invalid");
                }
            }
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
                    registrarInvalido(campoObligatorio.campo);
                }
            }

            let motivoValido = validarMotivoUrgencia();

            if (!motivoValido) {
                registrarInvalido(motivoUrgencia);
            }

            let fechaNacimientoEstimada = document.getElementById("fechaNacimientoEstimada");
            let fechaNacimientoValida = validarFechaNacimiento();

            if (!fechaNacimientoValida) {
                if (fechaNacimientoEstimada !== null) {
                    fechaNacimientoEstimada.checked = false;
                    fechaNacimientoEstimada.disabled = true;
                }
                registrarInvalido(campoFechaNacimiento);
            }

            let fechaFallecimientoEstimada = document.getElementById("fechaFallecimientoEstimada");
            let fechaFallecimientoValida = validarFechaFallecimiento();

            if (!fechaFallecimientoValida) {
                if (fechaFallecimientoEstimada !== null) {
                    fechaFallecimientoEstimada.checked = false;
                    fechaFallecimientoEstimada.disabled = true;
                }
                registrarInvalido(campoFechaFallecimiento);
            }

            let cumpleCondicionesModal = false;

            if (formularioValido) {
                if (
                    fallecido !== null &&
                    fallecido.checked &&
                    !fallecidoInicial &&
                    !confirmacionFallecimiento &&
                    modalBootstrap !== null
                ) {
                    cumpleCondicionesModal = true;
                }
            }

            if (!formularioValido) {

                evento.preventDefault();

                if (primerCampoInvalido !== null) {
                    primerCampoInvalido.focus();
                }

            } else if (cumpleCondicionesModal) {

                evento.preventDefault();
                modalBootstrap.show();
            }
        });
    }

    if (confirmarFallecimiento !== null && formulario !== null) {

        confirmarFallecimiento.addEventListener("click", function () {

            confirmacionFallecimiento = true;

            if (modalBootstrap !== null) {
                modalBootstrap.hide();
            }

            formulario.requestSubmit();
        });
    }
});