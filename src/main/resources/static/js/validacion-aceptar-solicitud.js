document.addEventListener("DOMContentLoaded", function () {
    let formulario = document.getElementById("formularioAceptarSolicitud");
    let archivoDocumentoVinculante = document.getElementById("archivoDocumentoVinculante");
    let fechaFirma = document.getElementById("fechaFirma");
    let fechaLimiteEsterilizacion = document.getElementById("fechaLimiteEsterilizacion");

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

    function validarDocumentoVinculantePdf() {
        let valido = true;
        if (archivoDocumentoVinculante !== null) {
            if (!archivoDocumentoVinculante.files || archivoDocumentoVinculante.files.length === 0) {
                mostrarError(archivoDocumentoVinculante, "errorArchivoDocumentoVinculante", "Debes adjuntar el contrato firmado en formato PDF");
                valido = false;
            } else {
                let archivo = archivoDocumentoVinculante.files[0];
                let nombreArchivo = archivo.name.toLowerCase();
                let tieneExtensionPdf = false;
                if (nombreArchivo.length >= 4) {
                    let extension = nombreArchivo.substring(nombreArchivo.length - 4);
                    if (extension === ".pdf") {
                        tieneExtensionPdf = true;
                    }
                }
                if (tieneExtensionPdf === false) {
                    mostrarError(archivoDocumentoVinculante, "errorArchivoDocumentoVinculante", "El contrato debe ser un archivo PDF");
                    valido = false;
                } else {
                    limpiarError(archivoDocumentoVinculante, "errorArchivoDocumentoVinculante");
                }
            }
        }
        return valido;
    }

    function validarFechaFirma() {
        let valido = true;
        if (fechaFirma !== null) {
            let valor = fechaFirma.value.trim();
            if (valor === "") {
                mostrarError(fechaFirma, "errorFechaFirma", "Debes indicar la fecha de firma");
                valido = false;
            } else {
                limpiarError(fechaFirma, "errorFechaFirma");
            }
        }
        return valido;
    }

    function validarFechaLimiteEsterilizacion() {
        let valido = true;
        if (fechaFirma !== null && fechaLimiteEsterilizacion !== null) {
            let firmaValor = fechaFirma.value.trim();
            let limiteValor = fechaLimiteEsterilizacion.value.trim();
            if (firmaValor !== "" && limiteValor !== "" && limiteValor < firmaValor) {
                mostrarError(fechaLimiteEsterilizacion, "errorFechaLimiteEsterilizacion", "La fecha límite de esterilización no puede ser anterior a la fecha de firma");
                valido = false;
            } else {
                limpiarError(fechaLimiteEsterilizacion, "errorFechaLimiteEsterilizacion");
            }
        }
        return valido;
    }

    if (archivoDocumentoVinculante !== null) {
        archivoDocumentoVinculante.addEventListener("change", function () {
            validarDocumentoVinculantePdf();
        });
    }

    if (fechaFirma !== null) {
        fechaFirma.addEventListener("change", function () {
            validarFechaFirma();
            validarFechaLimiteEsterilizacion();
        });
    }

    if (fechaLimiteEsterilizacion !== null) {
        fechaLimiteEsterilizacion.addEventListener("change", function () {
            validarFechaLimiteEsterilizacion();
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

            if (validarDocumentoVinculantePdf() === false) {
                registrarInvalido(archivoDocumentoVinculante);
            }
            if (validarFechaFirma() === false) {
                registrarInvalido(fechaFirma);
            }
            if (validarFechaLimiteEsterilizacion() === false) {
                registrarInvalido(fechaLimiteEsterilizacion);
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