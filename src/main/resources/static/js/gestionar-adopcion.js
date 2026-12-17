document.addEventListener("DOMContentLoaded", function () {
    let form = document.getElementById("formularioFormalizarAdopcion");
    let dropZone = document.getElementById("zonaArrastreDocumentoVinculante");
    let fileInput = document.getElementById("archivoDocumentoVinculante");
    let contenedorSeleccionado = document.getElementById("contenedorDocumentoVinculanteSeleccionado");
    let nombreDocumentoVinculante = document.getElementById("nombreDocumentoVinculanteSeleccionado");
    let detalleDocumentoVinculante = document.getElementById("detalleDocumentoVinculanteSeleccionado");
    let btnQuitar = document.getElementById("btnQuitarDocumentoVinculante");
    let errorCliente = document.getElementById("errorDocumentoVinculanteCliente");
    let btnAbrirModal = document.getElementById("btnAbrirConfirmacionFormalizar");
    let btnConfirmarEnvio = document.getElementById("btnConfirmarEnvioFormalizacion");
    let resumenDocumentoVinculanteModal = document.getElementById("resumenDocumentoVinculanteModal");
    let modalElement = document.getElementById("modalConfirmarFormalizacion");

    let fechaFirmaVisible = document.getElementById("fechaFirmaVisible");
    let fechaFirmaHidden = document.querySelector('input[name="fechaFirma"]');
    let errorFechaFirma = document.getElementById("errorFechaFirma");

    let fechaLimiteVisible = document.getElementById("fechaLimiteEsterilizacionVisible");
    let fechaLimiteHidden = document.querySelector('input[name="fechaLimiteEsterilizacion"]');
    let errorFechaLimite = document.getElementById("errorFechaLimiteEsterilizacion");

    function obtenerHoyIso() {
        let hoy = new Date();
        let anio = hoy.getFullYear();
        let mes = String(hoy.getMonth() + 1).padStart(2, "0");
        let dia = String(hoy.getDate()).padStart(2, "0");
        let hoyIso = anio + "-" + mes + "-" + dia;
        return hoyIso;
    }

    function calendarioLimiteTieneErrorVisible() {
        let tieneError = false;
        if (fechaLimiteVisible !== null) {
            let contenedorCalendario = fechaLimiteVisible.closest("[data-calendario]");
            let scope = null;
            if (contenedorCalendario !== null) {
                scope = contenedorCalendario.parentElement;
            } else {
                scope = fechaLimiteVisible.closest("form");
                if (scope === null) {
                    scope = fechaLimiteVisible.parentElement;
                }
            }
            if (scope !== null) {
                let leyenda = scope.querySelector(".leyenda-campo");
                if (leyenda !== null && leyenda.classList.contains("texto-acento") && leyenda.textContent.trim() !== "") {
                    tieneError = true;
                }
                let errorCalendario = scope.querySelector("#errorFormatoFecha");
                if (errorCalendario !== null && !errorCalendario.hidden && !errorCalendario.classList.contains("d-none") && errorCalendario.textContent.trim() !== "") {
                    tieneError = true;
                }
            }
        }
        return tieneError;
    }

    function mostrarErrorFechaFirma(mensaje) {
        if (fechaFirmaVisible !== null) {
            fechaFirmaVisible.classList.add("campo-error");
            fechaFirmaVisible.setAttribute("aria-invalid", "true");
        }
        if (errorFechaFirma !== null) {
            errorFechaFirma.textContent = mensaje;
            errorFechaFirma.classList.remove("d-none");
            errorFechaFirma.hidden = false;
        }
    }

    function limpiarErrorFechaFirma() {
        if (fechaFirmaVisible !== null) {
            fechaFirmaVisible.classList.remove("campo-error");
            fechaFirmaVisible.removeAttribute("aria-invalid");
        }
        if (errorFechaFirma !== null) {
            errorFechaFirma.textContent = "";
            errorFechaFirma.classList.add("d-none");
            errorFechaFirma.hidden = true;
        }
    }

    function validarFechaFirma() {
        let esValida = true;
        if (fechaFirmaHidden !== null) {
            let valorIso = "";
            if (fechaFirmaHidden.value) {
                valorIso = fechaFirmaHidden.value.trim();
            }
            let textoVisible = "";
            if (fechaFirmaVisible !== null && fechaFirmaVisible.value) {
                textoVisible = fechaFirmaVisible.value.trim();
            }
            let hoyIso = obtenerHoyIso();
            let errorFormatoCalendario = document.getElementById("errorFormatoFecha");
            let calendarioYaMostroError = false;
            if (errorFormatoCalendario !== null && errorFormatoCalendario.hidden === false && errorFormatoCalendario.textContent.trim() !== "") {
                calendarioYaMostroError = true;
            }

            if (valorIso === "") {
                if (calendarioYaMostroError) {
                    if (errorFechaFirma !== null) {
                        errorFechaFirma.textContent = "";
                        errorFechaFirma.classList.add("d-none");
                        errorFechaFirma.hidden = true;
                    }
                    if (fechaFirmaVisible !== null) {
                        fechaFirmaVisible.classList.add("campo-error");
                        fechaFirmaVisible.setAttribute("aria-invalid", "true");
                    }
                } else if (textoVisible !== "") {
                    mostrarErrorFechaFirma("La fecha de firma no es válida.");
                } else {
                    mostrarErrorFechaFirma("La fecha de firma es obligatoria");
                }
                esValida = false;
            } else if (valorIso > hoyIso) {
                mostrarErrorFechaFirma("La fecha de firma no puede ser posterior a hoy");
                esValida = false;
            } else {
                limpiarErrorFechaFirma();
            }
        }
        return esValida;
    }

    function mostrarErrorFechaLimite(mensaje) {
        if (fechaLimiteVisible !== null) {
            fechaLimiteVisible.classList.add("campo-error");
            fechaLimiteVisible.setAttribute("aria-invalid", "true");
        }
        if (mensaje === "" || calendarioLimiteTieneErrorVisible()) {
            if (errorFechaLimite !== null) {
                errorFechaLimite.textContent = "";
                errorFechaLimite.classList.add("d-none");
                errorFechaLimite.hidden = true;
            }
        } else {
            if (errorFechaLimite !== null) {
                errorFechaLimite.textContent = mensaje;
                errorFechaLimite.classList.remove("d-none");
                errorFechaLimite.hidden = false;
            }
        }
    }

    function limpiarErrorFechaLimite() {
        if (fechaLimiteVisible !== null) {
            fechaLimiteVisible.classList.remove("campo-error");
            fechaLimiteVisible.removeAttribute("aria-invalid");
        }
        if (errorFechaLimite !== null) {
            errorFechaLimite.textContent = "";
            errorFechaLimite.classList.add("d-none");
            errorFechaLimite.hidden = true;
        }
    }

    function validarFechaLimiteEsterilizacion() {
        let esValida = true;
        if (fechaLimiteHidden !== null) {
            let valorIso = "";
            if (fechaLimiteHidden.value) {
                valorIso = fechaLimiteHidden.value.trim();
            }
            let textoVisible = "";
            if (fechaLimiteVisible !== null && fechaLimiteVisible.value) {
                textoVisible = fechaLimiteVisible.value.trim();
            }
            let hoyIso = obtenerHoyIso();

            if (valorIso === "") {
                if (calendarioLimiteTieneErrorVisible()) {
                    mostrarErrorFechaLimite("");
                } else if (textoVisible !== "") {
                    mostrarErrorFechaLimite("La fecha límite de esterilización no es válida");
                } else {
                    mostrarErrorFechaLimite("Debes indicar la fecha límite de esterilización");
                }
                esValida = false;
            } else if (valorIso < hoyIso) {
                mostrarErrorFechaLimite("La fecha límite de esterilización no puede ser anterior a hoy");
                esValida = false;
            } else {
                limpiarErrorFechaLimite();
            }
        }
        return esValida;
    }

    function mostrarErrorDocumentoVinculante(mensaje) {
        if (errorCliente !== null) {
            errorCliente.textContent = mensaje;
            errorCliente.classList.remove("d-none");
        }
        if (dropZone !== null) {
            dropZone.classList.add("campo-error");
        }
    }

    function limpiarErrorDocumentoVinculante() {
        if (errorCliente !== null) {
            errorCliente.textContent = "";
            errorCliente.classList.add("d-none");
        }
        if (dropZone !== null) {
            dropZone.classList.remove("campo-error");
        }
    }

    function esPdf(file) {
        let resultado = false;
        if (file !== null && file !== undefined) {
            if (file.type === "application/pdf" || file.name.toLowerCase().endsWith(".pdf")) {
                resultado = true;
            }
        }
        return resultado;
    }

    function formatearTamano(bytes) {
        let textoTamano = "";
        if (bytes < 1024) {
            textoTamano = bytes + " B";
        } else if (bytes < 1024 * 1024) {
            textoTamano = (bytes / 1024).toFixed(1) + " KB";
        } else {
            textoTamano = (bytes / (1024 * 1024)).toFixed(2) + " MB";
        }
        return textoTamano;
    }

    function refrescarArchivo() {
        let archivo = null;
        if (fileInput !== null && fileInput.files && fileInput.files[0]) {
            archivo = fileInput.files[0];
        }
        let archivoValido = false;
        if (archivo === null) {
            if (contenedorSeleccionado !== null) {
                contenedorSeleccionado.classList.add("d-none");
            }
            if (nombreDocumentoVinculante !== null) {
                nombreDocumentoVinculante.textContent = "";
            }
            if (detalleDocumentoVinculante !== null) {
                detalleDocumentoVinculante.textContent = "";
            }
        } else if (esPdf(archivo) === false) {
            if (fileInput !== null) {
                fileInput.value = "";
            }
            if (contenedorSeleccionado !== null) {
                contenedorSeleccionado.classList.add("d-none");
            }
            mostrarErrorDocumentoVinculante("El contrato debe ser un archivo en formato PDF.");
        } else {
            limpiarErrorDocumentoVinculante();
            if (nombreDocumentoVinculante !== null) {
                nombreDocumentoVinculante.textContent = archivo.name;
            }
            if (detalleDocumentoVinculante !== null) {
                detalleDocumentoVinculante.textContent = formatearTamano(archivo.size);
            }
            if (contenedorSeleccionado !== null) {
                contenedorSeleccionado.classList.remove("d-none");
            }
            archivoValido = true;
        }
        return archivoValido;
    }

    if (form !== null && dropZone !== null && fileInput !== null && btnAbrirModal !== null && btnConfirmarEnvio !== null) {
        if (fechaFirmaVisible !== null) {
            fechaFirmaVisible.addEventListener("input", limpiarErrorFechaFirma);
            fechaFirmaVisible.addEventListener("blur", validarFechaFirma);
        }

        if (fechaFirmaHidden !== null) {
            fechaFirmaHidden.addEventListener("change", validarFechaFirma);
        }

        if (fechaLimiteVisible !== null) {
            fechaLimiteVisible.addEventListener("input", limpiarErrorFechaLimite);
            fechaLimiteVisible.addEventListener("blur", validarFechaLimiteEsterilizacion);
        }

        if (fechaLimiteHidden !== null) {
            fechaLimiteHidden.addEventListener("change", validarFechaLimiteEsterilizacion);
        }

        if (btnQuitar !== null) {
            btnQuitar.addEventListener("click", function () {
                fileInput.value = "";
                refrescarArchivo();
                limpiarErrorDocumentoVinculante();
            });
        }

        let eventosEntrada = ["dragenter", "dragover"];
        for (let nombreEvento of eventosEntrada) {
            dropZone.addEventListener(nombreEvento, function (evento) {
                evento.preventDefault();
                evento.stopPropagation();
                dropZone.classList.add("bg-light");
            });
        }

        let eventosSalida = ["dragleave", "drop"];
        for (let nombreEvento of eventosSalida) {
            dropZone.addEventListener(nombreEvento, function (evento) {
                evento.preventDefault();
                evento.stopPropagation();
                dropZone.classList.remove("bg-light");
            });
        }

        dropZone.addEventListener("drop", function (evento) {
            let archivos = null;
            if (evento.dataTransfer && evento.dataTransfer.files) {
                archivos = evento.dataTransfer.files;
            }
            if (archivos !== null && archivos.length > 0) {
                let dt = new DataTransfer();
                dt.items.add(archivos[0]);
                fileInput.files = dt.files;
                refrescarArchivo();
            }
        });

        fileInput.addEventListener("change", function () {
            refrescarArchivo();
        });

        btnAbrirModal.addEventListener("click", function () {
            if (refrescarArchivo() === false) {
                mostrarErrorDocumentoVinculante("Debes adjuntar el contrato firmado en formato PDF");
                dropZone.scrollIntoView({behavior: "smooth", block: "center"});
            } else if (validarFechaFirma() === false) {
                if (fechaFirmaVisible !== null) {
                    fechaFirmaVisible.focus();
                }
            } else if (validarFechaLimiteEsterilizacion() === false) {
                if (fechaLimiteVisible !== null) {
                    fechaLimiteVisible.focus();
                }
            } else {
                let archivo = fileInput.files[0];
                if (resumenDocumentoVinculanteModal !== null) {
                    resumenDocumentoVinculanteModal.textContent = "DocumentoVinculante adjunto: " + archivo.name;
                }

                if (window.bootstrap && modalElement !== null) {
                    let modalInstance = window.bootstrap.Modal.getOrCreateInstance(modalElement);
                    modalInstance.show();
                } else {
                    form.submit();
                }
            }
        });

        btnConfirmarEnvio.addEventListener("click", function () {
            if (validarFechaFirma() && validarFechaLimiteEsterilizacion()) {
                form.submit();
            }
        });
    }
});