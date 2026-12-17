document.addEventListener("DOMContentLoaded", function () {
    let formulario = document.getElementById("formularioEditarPersona");
    let nombre = document.getElementById("nombre");
    let apellido1 = document.getElementById("apellido1");
    let apellido2 = document.getElementById("apellido2");
    let email = document.getElementById("email");
    let prefijoPais = document.getElementById("prefijoPais");
    let telefono = document.getElementById("telefono");
    let tipoDocumentoIdentidad = document.getElementById("tipoDocumentoIdentidad");
    let numeroDocumentoIdentidad = document.getElementById("numeroDocumentoIdentidad");
    let fechaNacimiento = document.getElementById("fechaNacimiento");
    let fechaNacimientoVisible = document.getElementById("fechaNacimientoVisible");
    let direccionBasica = document.getElementById("direccionBasica");
    let detallesDireccion = document.getElementById("detallesDireccion");
    let codigoPostal = document.getElementById("codigoPostal");
    let ciudad = document.getElementById("ciudad");
    let provinciaEstado = document.getElementById("provinciaEstado");
    let paisId = document.getElementById("paisId");

    let contenedorCalendarioNac = null;
    if (fechaNacimiento !== null) {
        contenedorCalendarioNac = fechaNacimiento.closest("[data-calendario]");
    }
    let leyendaFecha = null;
    if (contenedorCalendarioNac !== null) {
        let padre = contenedorCalendarioNac.parentElement;
        if (padre !== null) {
            leyendaFecha = padre.querySelector(".leyenda-campo");
        }
        if (leyendaFecha === null && contenedorCalendarioNac.nextElementSibling !== null && contenedorCalendarioNac.nextElementSibling.classList.contains("leyenda-campo")) {
            leyendaFecha = contenedorCalendarioNac.nextElementSibling;
        }
    }
    if (leyendaFecha !== null && !leyendaFecha.dataset.textoOriginal) {
        leyendaFecha.dataset.textoOriginal = leyendaFecha.textContent.trim();
    }

    let camposObligatorios = [
        {
            campo: nombre,
            campoVisual: nombre,
            idError: "errorNombre",
            mensaje: "El nombre es obligatorio"
        },
        {
            campo: apellido1,
            campoVisual: apellido1,
            idError: "errorApellido1",
            mensaje: "El primer apellido es obligatorio"
        },
        {
            campo: email,
            campoVisual: email,
            idError: "errorEmail",
            mensaje: "El correo electrónico es obligatorio"
        },
        {
            campo: tipoDocumentoIdentidad,
            campoVisual: tipoDocumentoIdentidad,
            idError: "errorTipoDocumentoIdentidad",
            mensaje: "El tipo de documento es obligatorio"
        },
        {
            campo: numeroDocumentoIdentidad,
            campoVisual: numeroDocumentoIdentidad,
            idError: "errorNumeroDocumentoIdentidad",
            mensaje: "El número de documento es obligatorio"
        },
        {
            campo: direccionBasica,
            campoVisual: direccionBasica,
            idError: "errorDireccionBasica",
            mensaje: "La dirección es obligatoria"
        },
        {
            campo: codigoPostal,
            campoVisual: codigoPostal,
            idError: "errorCodigoPostal",
            mensaje: "El código postal es obligatorio"
        },
        {
            campo: ciudad,
            campoVisual: ciudad,
            idError: "errorCiudad",
            mensaje: "La ciudad es obligatoria"
        },
        {
            campo: provinciaEstado,
            campoVisual: provinciaEstado,
            idError: "errorProvinciaEstado",
            mensaje: "La provincia es obligatoria"
        },
        {
            campo: paisId,
            campoVisual: paisId,
            idError: "errorPaisId",
            mensaje: "El país es obligatorio"
        }
    ];

    let limitesLongitud = [
        {campo: nombre, max: 100, idError: "errorNombre", mensaje: "El nombre no puede superar los 100 caracteres"},
        {
            campo: apellido1,
            max: 100,
            idError: "errorApellido1",
            mensaje: "El primer apellido no puede superar los 100 caracteres"
        },
        {
            campo: apellido2,
            max: 100,
            idError: "errorApellido2",
            mensaje: "El segundo apellido no puede superar los 100 caracteres"
        },
        {
            campo: email,
            max: 150,
            idError: "errorEmail",
            mensaje: "El correo electrónico no puede superar los 150 caracteres"
        },
        {
            campo: prefijoPais,
            max: 10,
            idError: "errorPrefijoPais",
            mensaje: "El prefijo no puede superar los 10 caracteres"
        },
        {campo: telefono, max: 20, idError: "errorTelefono", mensaje: "El teléfono no puede superar los 20 caracteres"},
        {
            campo: numeroDocumentoIdentidad,
            max: 10,
            idError: "errorNumeroDocumentoIdentidad",
            mensaje: "El número de documento no puede superar los 10 caracteres"
        },
        {
            campo: direccionBasica,
            max: 255,
            idError: "errorDireccionBasica",
            mensaje: "La dirección no puede superar los 255 caracteres"
        },
        {
            campo: detallesDireccion,
            max: 255,
            idError: "errorDetallesDireccion",
            mensaje: "Los detalles de dirección no pueden superar los 255 caracteres"
        },
        {
            campo: codigoPostal,
            max: 20,
            idError: "errorCodigoPostal",
            mensaje: "El código postal no puede superar los 20 caracteres"
        },
        {campo: ciudad, max: 100, idError: "errorCiudad", mensaje: "La ciudad no puede superar los 100 caracteres"},
        {
            campo: provinciaEstado,
            max: 100,
            idError: "errorProvinciaEstado",
            mensaje: "La provincia no puede superar los 100 caracteres"
        }
    ];

    function obtenerValorRecortado(campo) {
        let valorRecortado = "";
        if (campo !== null && campo.value) {
            valorRecortado = campo.value.trim();
        }
        return valorRecortado;
    }

    function mostrarError(campoVisual, idError, mensaje) {
        if (campoVisual !== null) {
            campoVisual.classList.add("campo-error");
            campoVisual.setAttribute("aria-invalid", "true");
            campoVisual.setAttribute("aria-describedby", idError);

            let contenedorError = document.getElementById(idError);
            if (contenedorError === null) {
                contenedorError = document.createElement("div");
                contenedorError.id = idError;
                contenedorError.classList.add("mensaje-error-campo", "mt-1");
                contenedorError.setAttribute("aria-live", "polite");

                let grupoInput = campoVisual.closest(".input-group");
                let contenedorCalendario = campoVisual.closest("[data-calendario]");
                if (grupoInput !== null) {
                    grupoInput.insertAdjacentElement("afterend", contenedorError);
                } else if (contenedorCalendario !== null) {
                    contenedorCalendario.insertAdjacentElement("afterend", contenedorError);
                } else {
                    campoVisual.insertAdjacentElement("afterend", contenedorError);
                }
            }

            contenedorError.textContent = mensaje;
            contenedorError.hidden = false;
            contenedorError.classList.remove("d-none");
        }
    }

    function limpiarError(campoVisual, idError) {
        if (campoVisual !== null) {
            campoVisual.classList.remove("campo-error");
            campoVisual.removeAttribute("aria-invalid");
            campoVisual.removeAttribute("aria-describedby");
        }

        let contenedorError = document.getElementById(idError);
        if (contenedorError !== null) {
            contenedorError.remove();
        }
    }

    function ocultarErrorFormatoCalendario() {
        let errorFormato = document.getElementById("errorFormatoFecha");
        if (errorFormato !== null) {
            errorFormato.hidden = true;
            errorFormato.classList.add("d-none");
        }
        let errorServidor = document.getElementById("errorFechaNacimiento");
        if (errorServidor !== null) {
            errorServidor.remove();
        }
    }

    function actualizarMensajeFecha(mensajeError) {
        ocultarErrorFormatoCalendario();
        if (leyendaFecha !== null) {
            let textoInfo = "Introduce la fecha en formato dd/mm/aaaa";
            if (leyendaFecha.dataset.textoOriginal) {
                textoInfo = leyendaFecha.dataset.textoOriginal;
            }

            if (mensajeError) {
                leyendaFecha.textContent = mensajeError;
                leyendaFecha.classList.remove("texto-suave");
                leyendaFecha.classList.add("mensaje-error-campo", "texto-acento");
                leyendaFecha.hidden = false;
                if (fechaNacimientoVisible !== null) {
                    fechaNacimientoVisible.classList.add("campo-error");
                    fechaNacimientoVisible.setAttribute("aria-invalid", "true");
                }
            } else {
                leyendaFecha.textContent = textoInfo;
                leyendaFecha.classList.remove("mensaje-error-campo", "texto-acento");
                leyendaFecha.classList.add("texto-suave");
                leyendaFecha.hidden = false;
                if (fechaNacimientoVisible !== null) {
                    fechaNacimientoVisible.classList.remove("campo-error");
                    fechaNacimientoVisible.removeAttribute("aria-invalid");
                }
            }
        }
    }

    function construirFechaLocal(anio, mesZeroBased, dia) {
        let fecha = new Date(2000, 0, 1);
        fecha.setFullYear(anio, mesZeroBased, dia);
        fecha.setHours(0, 0, 0, 0);
        return fecha;
    }

    function obtenerFechaMaximaPermitida() {
        let hoy = new Date();
        hoy.setHours(0, 0, 0, 0);
        let fechaMaximaResultante = hoy;

        if (fechaNacimiento !== null && fechaNacimiento.dataset && fechaNacimiento.dataset.fechaMaxima) {
            let maxAttr = fechaNacimiento.dataset.fechaMaxima.trim();
            if (maxAttr === "hoy") {
                fechaMaximaResultante = hoy;
            } else {
                let matchIso = maxAttr.match(/^(\d{4})-(\d{2})-(\d{2})$/);
                if (matchIso !== null) {
                    let anio = Number.parseInt(matchIso[1], 10);
                    let mes = Number.parseInt(matchIso[2], 10) - 1;
                    let dia = Number.parseInt(matchIso[3], 10);
                    let fechaMax = construirFechaLocal(anio, mes, dia);
                    if (
                        !Number.isNaN(fechaMax.getTime()) &&
                        fechaMax.getFullYear() === anio &&
                        fechaMax.getMonth() === mes &&
                        fechaMax.getDate() === dia
                    ) {
                        fechaMaximaResultante = fechaMax;
                    }
                }
            }
        }

        return fechaMaximaResultante;
    }

    function validarFechaNacimiento(esEnvio, esMientrasEscribe) {
        let valido = true;
        let valorISO = obtenerValorRecortado(fechaNacimiento);
        let valorVisible = obtenerValorRecortado(fechaNacimientoVisible);
        let fechaMaxima = obtenerFechaMaximaPermitida();

        if (esMientrasEscribe) {
            let errorMientrasEscribe = "";
            if (valorISO !== "") {
                let partes = valorISO.split("-");
                if (partes.length === 3) {
                    let anio = Number.parseInt(partes[0], 10);
                    let mes = Number.parseInt(partes[1], 10) - 1;
                    let dia = Number.parseInt(partes[2], 10);
                    let fechaNac = construirFechaLocal(anio, mes, dia);
                    let hoy = new Date();
                    hoy.setHours(0, 0, 0, 0);
                    let fechaLimiteMayorEdad = construirFechaLocal(
                        hoy.getFullYear() - 18,
                        hoy.getMonth(),
                        hoy.getDate()
                    );

                    if (
                        !Number.isNaN(fechaNac.getTime()) &&
                        fechaNac.getFullYear() === anio &&
                        fechaNac.getMonth() === mes &&
                        fechaNac.getDate() === dia
                    ) {
                        if (fechaNac > fechaMaxima) {
                            errorMientrasEscribe = "La fecha debe ser anterior o igual a hoy";
                        } else if (fechaNac > fechaLimiteMayorEdad) {
                            errorMientrasEscribe = "La persona debe ser mayor de 18 años";
                        }
                    }
                }
            } else if (valorVisible !== "") {
                let normalizada = valorVisible.replace(/-/g, "/");
                let partesVisibles = normalizada.split("/");
                if (partesVisibles.length === 3 && partesVisibles[2].length === 4) {
                    let diaV = Number.parseInt(partesVisibles[0], 10);
                    let mesV = Number.parseInt(partesVisibles[1], 10) - 1;
                    let anioV = Number.parseInt(partesVisibles[2], 10);
                    let fechaV = construirFechaLocal(anioV, mesV, diaV);
                    if (
                        !Number.isNaN(fechaV.getTime()) &&
                        fechaV.getFullYear() === anioV &&
                        fechaV.getMonth() === mesV &&
                        fechaV.getDate() === diaV &&
                        fechaV > fechaMaxima
                    ) {
                        errorMientrasEscribe = "La fecha debe ser anterior o igual a hoy";
                    }
                }
            }
            if (errorMientrasEscribe !== "") {
                actualizarMensajeFecha(errorMientrasEscribe);
                valido = false;
            } else {
                actualizarMensajeFecha(null);
            }
        } else if (valorISO === "") {
            if (valorVisible !== "") {
                let normalizada = valorVisible.replace(/-/g, "/");
                let partesVisibles = normalizada.split("/");
                if (partesVisibles.length === 3 && partesVisibles[2].length === 4) {
                    let diaV = Number.parseInt(partesVisibles[0], 10);
                    let mesV = Number.parseInt(partesVisibles[1], 10) - 1;
                    let anioV = Number.parseInt(partesVisibles[2], 10);
                    let fechaV = construirFechaLocal(anioV, mesV, diaV);

                    if (
                        Number.isNaN(fechaV.getTime()) ||
                        fechaV.getFullYear() !== anioV ||
                        fechaV.getMonth() !== mesV ||
                        fechaV.getDate() !== diaV
                    ) {
                        actualizarMensajeFecha("La fecha de nacimiento no es válida");
                        valido = false;
                    } else if (fechaV > fechaMaxima) {
                        actualizarMensajeFecha("La fecha debe ser anterior o igual a hoy");
                        valido = false;
                    } else {
                        actualizarMensajeFecha("La fecha de nacimiento no es válida");
                        valido = false;
                    }
                } else {
                    actualizarMensajeFecha("La fecha de nacimiento no es válida");
                    valido = false;
                }
            } else if (esEnvio) {
                actualizarMensajeFecha("La fecha de nacimiento es obligatoria");
                valido = false;
            } else {
                actualizarMensajeFecha(null);
            }
        } else {
            let partes = valorISO.split("-");
            if (partes.length === 3) {
                let anio = Number.parseInt(partes[0], 10);
                let mes = Number.parseInt(partes[1], 10) - 1;
                let dia = Number.parseInt(partes[2], 10);

                let fechaNac = construirFechaLocal(anio, mes, dia);
                let hoy = new Date();
                hoy.setHours(0, 0, 0, 0);
                let fechaLimiteMayorEdad = construirFechaLocal(
                    hoy.getFullYear() - 18,
                    hoy.getMonth(),
                    hoy.getDate()
                );

                if (
                    Number.isNaN(fechaNac.getTime()) ||
                    fechaNac.getFullYear() !== anio ||
                    fechaNac.getMonth() !== mes ||
                    fechaNac.getDate() !== dia
                ) {
                    actualizarMensajeFecha("La fecha de nacimiento no es válida");
                    valido = false;
                } else if (fechaNac > fechaMaxima) {
                    actualizarMensajeFecha("La fecha debe ser anterior o igual a hoy");
                    valido = false;
                } else if (fechaNac > fechaLimiteMayorEdad) {
                    actualizarMensajeFecha("La persona debe ser mayor de 18 años");
                    valido = false;
                } else {
                    actualizarMensajeFecha(null);
                }
            }
        }

        return valido;
    }

    function validarCampoObligatorio(item) {
        let valido = true;
        if (item !== null && item.campo !== null) {
            let valor = obtenerValorRecortado(item.campo);
            if (valor === "") {
                mostrarError(item.campoVisual, item.idError, item.mensaje);
                valido = false;
            } else {
                limpiarError(item.campoVisual, item.idError);
            }
        }
        return valido;
    }

    function validarLongitudCampo(item) {
        let valido = true;
        if (item !== null && item.campo !== null) {
            let valor = obtenerValorRecortado(item.campo);
            if (valor.length > item.max) {
                mostrarError(item.campo, item.idError, item.mensaje);
                valido = false;
            } else {
                let esObligatorio = false;
                for (let ob of camposObligatorios) {
                    if (ob.campo === item.campo) {
                        esObligatorio = true;
                    }
                }
                if (esObligatorio === false) {
                    limpiarError(item.campo, item.idError);
                }
            }
        }
        return valido;
    }

    function validarEmailFormato() {
        let valido = true;
        if (email !== null) {
            let valor = obtenerValorRecortado(email);
            if (valor !== "") {
                let arrobaPos = valor.indexOf("@");
                let puntoPos = valor.lastIndexOf(".");
                if (arrobaPos < 1 || puntoPos <= arrobaPos + 1 || puntoPos === valor.length - 1) {
                    mostrarError(email, "errorEmail", "El correo electrónico no tiene un formato válido");
                    valido = false;
                }
            }
        }
        return valido;
    }

    function validarPrefijoYTelefono() {
        let valido = true;
        let regexSoloDigitos = /^[0-9]+$/;

        if (prefijoPais !== null) {
            let valorPrefijo = obtenerValorRecortado(prefijoPais);
            if (valorPrefijo !== "" && !regexSoloDigitos.test(valorPrefijo)) {
                mostrarError(prefijoPais, "errorPrefijoPais", "El prefijo solo debe contener números");
                valido = false;
            }
        }

        if (telefono !== null) {
            let valorTelefono = obtenerValorRecortado(telefono);
            if (valorTelefono !== "" && !regexSoloDigitos.test(valorTelefono)) {
                mostrarError(telefono, "errorTelefono", "El teléfono solo debe contener números");
                valido = false;
            }
        }

        return valido;
    }

    function validarDependenciaTelefonoPrefijo() {
        let valido = true;
        let valorPrefijo = obtenerValorRecortado(prefijoPais);
        let valorTelefono = obtenerValorRecortado(telefono);

        if (valorPrefijo !== "" && valorTelefono === "") {
            mostrarError(telefono, "errorTelefono", "El teléfono es obligatorio si indicas un prefijo");
            valido = false;
        } else if (valorTelefono !== "" && valorPrefijo === "") {
            mostrarError(prefijoPais, "errorPrefijoPais", "El prefijo es obligatorio si indicas un teléfono");
            valido = false;
        } else {
            if (valorPrefijo === "") {
                limpiarError(prefijoPais, "errorPrefijoPais");
            }
            if (valorTelefono === "") {
                limpiarError(telefono, "errorTelefono");
            }
        }

        return valido;
    }

    function validarDocumentoIdentidad() {
        let valido = true;
        if (tipoDocumentoIdentidad !== null && numeroDocumentoIdentidad !== null) {
            let tipo = tipoDocumentoIdentidad.value.trim().toUpperCase();
            let numero = obtenerValorRecortado(numeroDocumentoIdentidad).toUpperCase();

            if (numero !== "" && tipo !== "") {
                if (tipo === "DNI" || tipo === "NIE") {
                    if (typeof esDniONieValido === "function") {
                        if (esDniONieValido(numero, tipo) === false) {
                            mostrarError(
                                numeroDocumentoIdentidad,
                                "errorNumeroDocumentoIdentidad",
                                "El " + tipo + " introducido o su letra de control no son válidos"
                            );
                            valido = false;
                        } else {
                            limpiarError(numeroDocumentoIdentidad, "errorNumeroDocumentoIdentidad");
                        }
                    }
                } else if (tipo === "PASAPORTE") {
                    if (/^[A-Z0-9]{5,10}$/.test(numero) === false) {
                        mostrarError(
                            numeroDocumentoIdentidad,
                            "errorNumeroDocumentoIdentidad",
                            "El formato del pasaporte no es válido (entre 5 y 10 caracteres alfanuméricos)"
                        );
                        valido = false;
                    } else {
                        limpiarError(numeroDocumentoIdentidad, "errorNumeroDocumentoIdentidad");
                    }
                }
            }
        }
        return valido;
    }

    for (let item of camposObligatorios) {
        if (item !== null && item.campo !== null) {
            let eventoNombre = "input";
            if (item.campo.tagName === "SELECT" || item.campo.type === "hidden") {
                eventoNombre = "change";
            }
            item.campo.addEventListener(eventoNombre, function () {
                validarCampoObligatorio(item);
            });
        }
    }

    if (fechaNacimiento !== null) {
        fechaNacimiento.addEventListener("change", function () {
            validarFechaNacimiento(false, false);
        });
    }

    if (fechaNacimientoVisible !== null) {
        fechaNacimientoVisible.addEventListener("input", function () {
            validarFechaNacimiento(false, true);
        });
        fechaNacimientoVisible.addEventListener("blur", function () {
            validarFechaNacimiento(false, false);
        });
    }

    for (let item of limitesLongitud) {
        if (item !== null && item.campo !== null) {
            item.campo.addEventListener("input", function () {
                validarLongitudCampo(item);
            });
        }
    }

    if (email !== null) {
        email.addEventListener("blur", function () {
            if (obtenerValorRecortado(email) !== "") {
                validarEmailFormato();
            }
        });
    }

    if (prefijoPais !== null) {
        prefijoPais.addEventListener("input", function () {
            limpiarError(prefijoPais, "errorPrefijoPais");
            validarLongitudCampo({
                campo: prefijoPais,
                max: 10,
                idError: "errorPrefijoPais",
                mensaje: "El prefijo no puede superar los 10 caracteres"
            });
            validarPrefijoYTelefono();
            validarDependenciaTelefonoPrefijo();
        });
        prefijoPais.addEventListener("blur", function () {
            validarPrefijoYTelefono();
            validarDependenciaTelefonoPrefijo();
        });
    }

    if (telefono !== null) {
        telefono.addEventListener("input", function () {
            limpiarError(telefono, "errorTelefono");
            validarLongitudCampo({
                campo: telefono,
                max: 20,
                idError: "errorTelefono",
                mensaje: "El teléfono no puede superar los 20 caracteres"
            });
            validarPrefijoYTelefono();
            validarDependenciaTelefonoPrefijo();
        });
        telefono.addEventListener("blur", function () {
            validarPrefijoYTelefono();
            validarDependenciaTelefonoPrefijo();
        });
    }

    if (tipoDocumentoIdentidad !== null && numeroDocumentoIdentidad !== null) {
        tipoDocumentoIdentidad.addEventListener("change", function () {
            if (obtenerValorRecortado(numeroDocumentoIdentidad) !== "") {
                limpiarError(numeroDocumentoIdentidad, "errorNumeroDocumentoIdentidad");
                validarDocumentoIdentidad();
            }
        });
        numeroDocumentoIdentidad.addEventListener("blur", function () {
            if (obtenerValorRecortado(numeroDocumentoIdentidad) !== "") {
                validarDocumentoIdentidad();
            }
        });
    }

    if (formulario !== null) {
        formulario.addEventListener("submit", function (evento) {
            let formularioValido = true;
            let primerCampoInvalido = null;

            function registrarInvalido(campoVisual) {
                formularioValido = false;
                if (primerCampoInvalido === null && campoVisual !== null) {
                    primerCampoInvalido = campoVisual;
                }
            }

            for (let item of camposObligatorios) {
                if (validarCampoObligatorio(item) === false) {
                    registrarInvalido(item.campoVisual);
                }
            }

            for (let item of limitesLongitud) {
                if (validarLongitudCampo(item) === false) {
                    registrarInvalido(item.campo);
                }
            }

            if (validarEmailFormato() === false) {
                registrarInvalido(email);
            }

            if (validarPrefijoYTelefono() === false) {
                if (prefijoPais !== null && prefijoPais.classList.contains("campo-error")) {
                    registrarInvalido(prefijoPais);
                } else {
                    registrarInvalido(telefono);
                }
            }

            if (validarDependenciaTelefonoPrefijo() === false) {
                if (prefijoPais !== null && prefijoPais.classList.contains("campo-error")) {
                    registrarInvalido(prefijoPais);
                } else {
                    registrarInvalido(telefono);
                }
            }

            if (validarDocumentoIdentidad() === false) {
                registrarInvalido(numeroDocumentoIdentidad);
            }

            if (validarFechaNacimiento(true, false) === false) {
                let campoFechaInvalido = fechaNacimiento;
                if (fechaNacimientoVisible !== null) {
                    campoFechaInvalido = fechaNacimientoVisible;
                }
                registrarInvalido(campoFechaInvalido);
            }

            if (formularioValido === false) {
                evento.preventDefault();
                if (primerCampoInvalido !== null) {
                    primerCampoInvalido.focus();
                }
            }
        });
    }
});