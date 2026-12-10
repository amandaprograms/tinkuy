document.addEventListener("DOMContentLoaded", function () {

    let formulario = document.getElementById("formularioRegistroSolicitud");
    let email = document.getElementById("email");
    let password = document.getElementById("password");
    let confirmarPassword = document.getElementById("confirmarPassword");
    let nombre = document.getElementById("nombre");
    let apellido1 = document.getElementById("apellido1");
    let telefono = document.getElementById("telefono");
    let tipoSolicitud = document.getElementById("tipoSolicitud");
    let archivoCuestionario = document.getElementById("archivoCuestionario");

    let camposObligatorios = [
        {
            campo: email,
            idError: "errorEmail",
            mensaje: "Debes indicar un correo electrónico"
        },
        {
            campo: password,
            idError: "errorPassword",
            mensaje: "Debes indicar una contraseña"
        },
        {
            campo: confirmarPassword,
            idError: "errorConfirmarPassword",
            mensaje: "Debes confirmar la contraseña"
        },
        {
            campo: nombre,
            idError: "errorNombre",
            mensaje: "Debes indicar tu nombre"
        },
        {
            campo: apellido1,
            idError: "errorApellido1",
            mensaje: "Debes indicar tu primer apellido"
        },
        {
            campo: telefono,
            idError: "errorTelefono",
            mensaje: "Debes indicar un teléfono de contacto"
        },
        {
            campo: tipoSolicitud,
            idError: "errorTipoSolicitud",
            mensaje: "Debes seleccionar un tipo de solicitud"
        },
        {
            campo: archivoCuestionario,
            idError: "errorArchivoCuestionario",
            mensaje: "Debes adjuntar el cuestionario en formato PDF"
        }
    ];

    function obtenerValorRecortado(campo) {
        let valorRecortado = "";
        if (campo !== null && campo.value) {
            valorRecortado = campo.value.trim();
        }
        return valorRecortado;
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
            if (item.campo.type === "file") {
                if (!item.campo.files || item.campo.files.length === 0) {
                    mostrarError(item.campo, item.idError, item.mensaje);
                    valido = false;
                } else {
                    limpiarError(item.campo, item.idError);
                }
            } else {
                let valor = obtenerValorRecortado(item.campo);
                if (valor === "") {
                    mostrarError(item.campo, item.idError, item.mensaje);
                    valido = false;
                } else {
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
                    mostrarError(email, "errorEmail", "El formato del correo electrónico no es válido");
                    valido = false;
                } else {
                    limpiarError(email, "errorEmail");
                }
            }
        }
        return valido;
    }

    function validarPasswords() {
        let valido = true;
        if (password !== null && confirmarPassword !== null) {
            let passValor = password.value;
            let confValor = confirmarPassword.value;
            if (passValor !== "" && confValor !== "" && passValor !== confValor) {
                mostrarError(confirmarPassword, "errorConfirmarPassword", "Las contraseñas no coinciden");
                valido = false;
            }
        }
        return valido;
    }

    function validarPdfCuestionario() {
        let valido = true;
        if (archivoCuestionario !== null && archivoCuestionario.files && archivoCuestionario.files.length > 0) {
            let archivo = archivoCuestionario.files[0];
            let nombreArchivo = archivo.name.toLowerCase();
            let tieneExtensionPdf = false;
            if (nombreArchivo.length >= 4) {
                let extension = nombreArchivo.substring(nombreArchivo.length - 4);
                if (extension === ".pdf") {
                    tieneExtensionPdf = true;
                }
            }
            if (!tieneExtensionPdf) {
                mostrarError(archivoCuestionario, "errorArchivoCuestionario", "El cuestionario debe ser un archivo PDF");
                valido = false;
            } else {
                limpiarError(archivoCuestionario, "errorArchivoCuestionario");
            }
        }
        return valido;
    }

    for (let i = 0; i < camposObligatorios.length; i++) {
        let item = camposObligatorios[i];
        if (item !== null && item.campo !== null) {
            let eventoNombre = "input";
            if (item.campo.tagName === "SELECT" || item.campo.type === "file") {
                eventoNombre = "change";
            }
            item.campo.addEventListener(eventoNombre, function () {
                validarCampoObligatorio(item);
            });
        }
    }

    if (archivoCuestionario !== null) {
        archivoCuestionario.addEventListener("change", function () {
            let obligatorioValido = validarCampoObligatorio({
                campo: archivoCuestionario,
                idError: "errorArchivoCuestionario",
                mensaje: "Debes adjuntar el cuestionario en formato PDF"
            });
            if (obligatorioValido) {
                validarPdfCuestionario();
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

            let emailOk = validarEmailFormato();
            if (!emailOk) {
                registrarInvalido(email);
            }

            let pdfOk = validarPdfCuestionario();
            if (!pdfOk) {
                registrarInvalido(archivoCuestionario);
            }

            let passOk = validarPasswords();
            if (!passOk) {
                registrarInvalido(confirmarPassword);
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