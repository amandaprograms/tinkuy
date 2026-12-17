document.addEventListener("DOMContentLoaded", function () {
    let LETRAS_CONTROL_DOC = "TRWAGMYFPDXBNJZSQVHLCKE";

    let formulario = document.getElementById("formularioSolicitudAdopcion");
    let campoTipoDocumento = document.getElementById("tipoDocumentoIdentidad");
    let campoNumeroDocumento = document.getElementById("numeroDocumentoIdentidad");
    let campoFechaNacimiento = document.getElementById("fichaPersonaFechaNacimientoVisible");
    let fechaNacimiento = document.getElementById("fichaPersonaFechaNacimiento");
    let archivoCuestionario = document.getElementById("archivoCuestionario");
    let zonaArrastre = document.getElementById("zonaArrastreCuestionario");
    let avisoCuestionario = document.getElementById("errorCuestionarioCliente");

    let cuestionarioRequerido = false;
    if (archivoCuestionario !== null && archivoCuestionario.hasAttribute("required")) {
        cuestionarioRequerido = true;
    }

    let camposObligatorios = [
        {
            campo: campoTipoDocumento,
            idError: "errorTipoDoc",
            mensaje: "El tipo de documento es obligatorio"
        },
        {
            campo: document.getElementById("direccionBasica"),
            idError: "errorDirBasica",
            mensaje: "La dirección básica es obligatoria"
        },
        {
            campo: document.getElementById("codigoPostal"),
            idError: "errorCodPostal",
            mensaje: "El código postal es obligatorio"
        },
        {
            campo: document.getElementById("ciudad"),
            idError: "errorCiudad",
            mensaje: "La ciudad es obligatoria"
        },
        {
            campo: document.getElementById("provinciaEstado"),
            idError: "errorProvinciaEstado",
            mensaje: "La provincia o estado es obligatoria"
        },
        {
            campo: document.getElementById("paisId"),
            idError: "errorPaisId",
            mensaje: "El país es obligatorio"
        }
    ];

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
            if (leyenda === null && campo.nextElementSibling !== null && campo.nextElementSibling.classList.contains("leyenda-campo")) {
                leyenda = campo.nextElementSibling;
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

    function registrarLeyendasOriginales() {
        let leyendas = document.querySelectorAll(".leyenda-campo");
        for (let leyenda of leyendas) {
            if (!leyenda.dataset.textoOriginal) {
                leyenda.dataset.textoOriginal = leyenda.textContent.trim();
            }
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

    function obtenerValorRecortado(campo) {
        let valorRecortado = "";
        if (campo && campo.value) {
            valorRecortado = campo.value.trim();
        }
        return valorRecortado;
    }

    function normalizarDocumento(valor) {
        let resultado = "";
        if (valor && typeof valor === "string") {
            let mayusculas = valor.trim().toUpperCase();
            resultado = mayusculas.replace(/[\s-]/g, "");
        }
        return resultado;
    }

    function normalizarNumeroNie(valor) {
        let base = "";
        if (valor.startsWith("X")) {
            base = "0" + valor.slice(1);
        } else if (valor.startsWith("Y")) {
            base = "1" + valor.slice(1);
        } else if (valor.startsWith("Z")) {
            base = "2" + valor.slice(1);
        }
        return base;
    }

    function calcularLetraDocumentoEs(valor) {
        let limpio = normalizarDocumento(valor);
        let letra = "";
        if (/^\d{8}[A-Z]?$/.test(limpio)) {
            let numero = Number.parseInt(limpio.slice(0, 8), 10);
            letra = LETRAS_CONTROL_DOC[numero % 23];
        } else if (/^[XYZ]\d{7}[A-Z]?$/.test(limpio)) {
            let baseNumerica = normalizarNumeroNie(limpio.slice(0, 8));
            if (baseNumerica !== "") {
                let numero = Number.parseInt(baseNumerica, 10);
                letra = LETRAS_CONTROL_DOC[numero % 23];
            }
        }
        return letra;
    }

    function esDniONieValido(valor, tipoDocumento) {
        let limpio = normalizarDocumento(valor);
        let tipo = "";
        if (tipoDocumento) {
            tipo = tipoDocumento.trim().toUpperCase();
        }
        let esDni = false;
        if (/^\d{8}[A-Z]$/.test(limpio)) {
            esDni = true;
        }
        let esNie = false;
        if (/^[XYZ]\d{7}[A-Z]$/.test(limpio)) {
            esNie = true;
        }
        let valido = true;
        if (tipo === "DNI" && esDni === false) {
            valido = false;
        }
        if (valido && tipo === "NIE" && esNie === false) {
            valido = false;
        }
        if (valido && tipo !== "DNI" && tipo !== "NIE" && esDni === false && esNie === false) {
            valido = false;
        }
        if (valido) {
            let letraEsperada = calcularLetraDocumentoEs(limpio);
            if (letraEsperada === "" || limpio.slice(-1) !== letraEsperada) {
                valido = false;
            }
        }
        return valido;
    }

    function formatearFechaIso(fecha) {
        let anio = fecha.getFullYear();
        let mes = String(fecha.getMonth() + 1).padStart(2, "0");
        let dia = String(fecha.getDate()).padStart(2, "0");
        let iso = anio + "-" + mes + "-" + dia;
        return iso;
    }

    function obtenerFechaActual() {
        let hoy = new Date();
        let fechaActual = formatearFechaIso(hoy);
        return fechaActual;
    }

    function obtenerFechaMaximaMayoriaEdad() {
        let fechaLimite = new Date();
        fechaLimite.setFullYear(fechaLimite.getFullYear() - 18);
        let fechaMax = formatearFechaIso(fechaLimite);
        return fechaMax;
    }

    function parsearFechaAFechaIso(valor) {
        let iso = "";
        if (valor && typeof valor === "string") {
            let limpio = valor.trim();
            if (/^\d{4}-\d{2}-\d{2}$/.test(limpio)) {
                iso = limpio;
            } else {
                let matchEs = /^(\d{1,2})[/-](\d{1,2})[/-](\d{4})$/.exec(limpio);
                if (matchEs) {
                    let dia = matchEs[1].padStart(2, "0");
                    let mes = matchEs[2].padStart(2, "0");
                    let anio = matchEs[3];
                    iso = anio + "-" + mes + "-" + dia;
                }
            }
        }
        return iso;
    }

    function esFechaCalendarioReal(fechaIso) {
        let real = false;
        if (/^\d{4}-\d{2}-\d{2}$/.test(fechaIso)) {
            let partes = fechaIso.split("-");
            let anio = Number.parseInt(partes[0], 10);
            let mes = Number.parseInt(partes[1], 10);
            let dia = Number.parseInt(partes[2], 10);
            let fecha = new Date(anio, mes - 1, dia);
            if (anio > 0 && fecha.getFullYear() === anio && fecha.getMonth() === mes - 1 && fecha.getDate() === dia) {
                real = true;
            }
        }
        return real;
    }

    function tieneErrorFormatoFecha(campo) {
        let tieneError = false;
        if (campo !== null) {
            let contenedorCalendario = campo.closest("[data-calendario]");
            if (contenedorCalendario !== null && contenedorCalendario.parentElement !== null) {
                let errorFormato = contenedorCalendario.parentElement.querySelector("#errorFormatoFecha");
                if (errorFormato !== null && !errorFormato.hidden) {
                    tieneError = true;
                }
            }
        }
        return tieneError;
    }

    function obtenerDestinoError(campo, idError) {
        let contenedorError = document.getElementById(idError);
        if (contenedorError === null && campo !== null) {
            contenedorError = document.createElement("div");
            contenedorError.id = idError;
            contenedorError.classList.add("mensaje-error-campo", "mt-1");
            contenedorError.setAttribute("aria-live", "polite");
            let contenedorCalendario = campo.closest("[data-calendario]");
            if (contenedorCalendario !== null && contenedorCalendario.nextElementSibling !== null) {
                contenedorCalendario.nextElementSibling.insertAdjacentElement("afterend", contenedorError);
            } else {
                campo.insertAdjacentElement("afterend", contenedorError);
            }
        }
        return contenedorError;
    }

    function mostrarError(campo, idError, mensaje) {
        if (campo) {
            campo.classList.add("campo-error");
            campo.setAttribute("aria-invalid", "true");
            let leyenda = obtenerLeyendaDeCampo(campo);
            if (leyenda !== null) {
                aplicarErrorEnLeyenda(leyenda, mensaje);
                let errorExistente = document.getElementById(idError);
                if (errorExistente !== null) {
                    errorExistente.remove();
                }
            } else {
                let contenedorError = obtenerDestinoError(campo, idError);
                if (contenedorError !== null) {
                    contenedorError.classList.remove("d-none");
                    contenedorError.hidden = false;
                    contenedorError.textContent = mensaje;
                }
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

    function validarCampoObligatorio(item) {
        let valido = true;
        if (item && item.campo) {
            let campo = item.campo;
            let valor = obtenerValorRecortado(campo);
            if (valor === "") {
                mostrarError(campo, item.idError, item.mensaje);
                valido = false;
            } else {
                limpiarError(campo, item.idError);
                campo.removeAttribute("aria-invalid");
            }
        }
        return valido;
    }

    function validarNumeroDocumento() {
        let valido = true;
        if (campoNumeroDocumento !== null) {
            let valor = obtenerValorRecortado(campoNumeroDocumento);
            let tipoDoc = "";
            if (campoTipoDocumento) {
                tipoDoc = campoTipoDocumento.value.trim().toUpperCase();
            }
            if (valor === "") {
                mostrarError(campoNumeroDocumento, "errorNumDoc", "El número de documento es obligatorio");
                valido = false;
            } else if ((tipoDoc === "DNI" || tipoDoc === "NIE" || tipoDoc === "") && esDniONieValido(valor, tipoDoc) === false) {
                mostrarError(campoNumeroDocumento, "errorNumDoc", "El número de documento no es válido");
                valido = false;
            } else {
                if (tipoDoc === "DNI" || tipoDoc === "NIE" || tipoDoc === "") {
                    let limpio = normalizarDocumento(valor);
                    if (campoNumeroDocumento.value !== limpio) {
                        campoNumeroDocumento.value = limpio;
                    }
                }
                limpiarError(campoNumeroDocumento, "errorNumDoc");
                campoNumeroDocumento.removeAttribute("aria-invalid");
            }
        }
        return valido;
    }

    function validarFechaNacimiento() {
        let valido = true;
        if (campoFechaNacimiento !== null) {
            let valorVisible = obtenerValorRecortado(campoFechaNacimiento);
            let isoOculto = "";
            if (fechaNacimiento) {
                isoOculto = parsearFechaAFechaIso(fechaNacimiento.value);
            }
            let isoVisible = parsearFechaAFechaIso(valorVisible);
            let errorFormato = tieneErrorFormatoFecha(campoFechaNacimiento);
            if (valorVisible === "" && isoOculto === "") {
                mostrarError(campoFechaNacimiento, "errorFechaNacFicha", "La fecha de nacimiento es obligatoria");
                valido = false;
            } else if (errorFormato) {
                limpiarError(campoFechaNacimiento, "errorFechaNacFicha");
                campoFechaNacimiento.classList.add("campo-error");
                campoFechaNacimiento.setAttribute("aria-invalid", "true");
                valido = false;
            } else {
                let fechaEvaluar = isoOculto;
                if (valorVisible !== "") {
                    fechaEvaluar = isoVisible;
                }
                if (fechaEvaluar === "" || esFechaCalendarioReal(fechaEvaluar) === false) {
                    mostrarError(campoFechaNacimiento, "errorFechaNacFicha", "La fecha de nacimiento no es válida");
                    valido = false;
                } else if (fechaEvaluar > obtenerFechaActual()) {
                    mostrarError(campoFechaNacimiento, "errorFechaNacFicha", "La fecha de nacimiento no puede ser futura");
                    valido = false;
                } else if (fechaEvaluar > obtenerFechaMaximaMayoriaEdad()) {
                    mostrarError(campoFechaNacimiento, "errorFechaNacFicha", "Debes ser mayor de 18 años para solicitar una adopción");
                    valido = false;
                } else {
                    if (fechaNacimiento && fechaNacimiento.value === "" && fechaEvaluar !== "") {
                        fechaNacimiento.value = fechaEvaluar;
                    }
                    limpiarError(campoFechaNacimiento, "errorFechaNacFicha");
                    campoFechaNacimiento.removeAttribute("aria-invalid");
                }
            }
        }
        return valido;
    }

    function validarArchivoCuestionario() {
        let valido = true;
        let textoPendiente = "Debes descargar la plantilla proporcionada en el apartado 2, completarla y adjuntar el PDF antes de enviar tu solicitud.";
        if (archivoCuestionario !== null && cuestionarioRequerido) {
            let tieneArchivo = false;
            if (archivoCuestionario.files !== null && archivoCuestionario.files.length > 0) {
                tieneArchivo = true;
            }
            if (tieneArchivo === false) {
                if (zonaArrastre !== null) {
                    zonaArrastre.classList.add("campo-error");
                }
                archivoCuestionario.setAttribute("aria-invalid", "true");
                if (avisoCuestionario !== null) {
                    avisoCuestionario.innerHTML = "<div class=\"fw-bold mb-1\">Cuestionario pendiente de subir</div><div>" + textoPendiente + "</div>";
                    avisoCuestionario.classList.remove("d-none");
                }
                valido = false;
            } else {
                if (zonaArrastre !== null) {
                    zonaArrastre.classList.remove("campo-error");
                }
                archivoCuestionario.removeAttribute("aria-invalid");
                if (avisoCuestionario !== null && avisoCuestionario.textContent.indexOf("Cuestionario pendiente de subir") !== -1) {
                    avisoCuestionario.innerHTML = "";
                    avisoCuestionario.classList.add("d-none");
                }
            }
        }
        return valido;
    }

    registrarLeyendasOriginales();

    for (let item of camposObligatorios) {
        if (item && item.campo) {
            let evento = "input";
            if (item.campo.tagName === "SELECT") {
                evento = "change";
            }
            item.campo.addEventListener(evento, function () {
                validarCampoObligatorio(item);
            });
            item.campo.addEventListener("blur", function () {
                validarCampoObligatorio(item);
            });
        }
    }

    if (campoNumeroDocumento !== null) {
        campoNumeroDocumento.addEventListener("input", function () {
            limpiarError(campoNumeroDocumento, "errorNumDoc");
            campoNumeroDocumento.removeAttribute("aria-invalid");
        });

        campoNumeroDocumento.addEventListener("blur", function () {
            validarNumeroDocumento();
        });
    }

    if (campoTipoDocumento !== null && campoNumeroDocumento !== null) {
        campoTipoDocumento.addEventListener("change", function () {
            if (obtenerValorRecortado(campoNumeroDocumento) !== "") {
                validarNumeroDocumento();
            }
        });
    }

    if (campoFechaNacimiento !== null) {
        campoFechaNacimiento.addEventListener("input", function () {
            let valorVisible = obtenerValorRecortado(campoFechaNacimiento);
            let isoVisible = parsearFechaAFechaIso(valorVisible);
            if (valorVisible === "") {
                limpiarError(campoFechaNacimiento, "errorFechaNacFicha");
                if (tieneErrorFormatoFecha(campoFechaNacimiento) === false) {
                    campoFechaNacimiento.removeAttribute("aria-invalid");
                }
            } else if (isoVisible !== "" && esFechaCalendarioReal(isoVisible)) {
                validarFechaNacimiento();
            } else {
                limpiarError(campoFechaNacimiento, "errorFechaNacFicha");
                if (tieneErrorFormatoFecha(campoFechaNacimiento) === false) {
                    campoFechaNacimiento.removeAttribute("aria-invalid");
                }
            }
        });

        campoFechaNacimiento.addEventListener("change", function () {
            validarFechaNacimiento();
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

    if (archivoCuestionario !== null) {
        archivoCuestionario.addEventListener("change", function () {
            if (archivoCuestionario.files && archivoCuestionario.files.length > 0) {
                if (zonaArrastre !== null) {
                    zonaArrastre.classList.remove("campo-error");
                }
                archivoCuestionario.removeAttribute("aria-invalid");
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

            for (let item of camposObligatorios) {
                if (validarCampoObligatorio(item) === false) {
                    registrarInvalido(item.campo);
                }
            }

            if (validarNumeroDocumento() === false) {
                registrarInvalido(campoNumeroDocumento);
            }

            if (validarFechaNacimiento() === false) {
                registrarInvalido(campoFechaNacimiento);
            }

            if (validarArchivoCuestionario() === false) {
                let destinoArchivo = archivoCuestionario;
                if (zonaArrastre !== null) {
                    destinoArchivo = zonaArrastre;
                }
                registrarInvalido(destinoArchivo);
            }

            if (formularioValido === false) {
                evento.preventDefault();
                if (primerCampoInvalido !== null && typeof primerCampoInvalido.focus === "function") {
                    primerCampoInvalido.focus();
                }
            } else if (campoNumeroDocumento !== null) {
                let tipoDoc = "";
                if (campoTipoDocumento) {
                    tipoDoc = campoTipoDocumento.value.trim().toUpperCase();
                }
                if (tipoDoc === "DNI" || tipoDoc === "NIE" || tipoDoc === "") {
                    campoNumeroDocumento.value = normalizarDocumento(campoNumeroDocumento.value);
                }
            }
        });
    }
});