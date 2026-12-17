document.addEventListener("DOMContentLoaded", function () {
    let zonaArrastre = document.getElementById("zonaArrastreCuestionario");
    let inputArchivo = document.getElementById("archivoCuestionario");
    let contenedorArchivo = document.getElementById("contenedorArchivoSeleccionado");
    let nombrePdf = document.getElementById("nombrePdfSeleccionado");
    let detallePdf = document.getElementById("detallePdfSeleccionado");
    let btnQuitar = document.getElementById("btnQuitarPdf");
    let avisoError = document.getElementById("errorCuestionarioCliente");

    function mostrarError(mensaje) {
        if (avisoError !== null) {
            if (!mensaje) {
                avisoError.textContent = "";
                avisoError.classList.add("d-none");
                if (zonaArrastre !== null) {
                    zonaArrastre.classList.remove("campo-error");
                }
            } else {
                avisoError.textContent = mensaje;
                avisoError.classList.remove("d-none");
                if (zonaArrastre !== null) {
                    zonaArrastre.classList.add("campo-error");
                }
            }
        }
    }

    function formatearTamano(bytes) {
        let resultado = "";
        if (bytes < 1024) {
            resultado = bytes + " B";
        } else {
            let kb = bytes / 1024;
            if (kb < 1024) {
                resultado = kb.toFixed(1) + " KB";
            } else {
                let mb = kb / 1024;
                resultado = mb.toFixed(2) + " MB";
            }
        }
        return resultado;
    }

    function esArchivoPdf(archivo) {
        let valido = false;
        if (archivo !== null && archivo.name) {
            let nombreMinusculas = archivo.name.toLowerCase();
            let tieneExtensionPdf = false;
            if (nombreMinusculas.endsWith(".pdf")) {
                tieneExtensionPdf = true;
            }
            let tieneTipoPdf = false;
            if (archivo.type === "application/pdf" || archivo.type === "") {
                tieneTipoPdf = true;
            }
            if (tieneExtensionPdf && tieneTipoPdf) {
                valido = true;
            }
        }
        return valido;
    }

    function obtenerArchivoSeleccionado() {
        let archivoSeleccionado = null;
        if (inputArchivo !== null && inputArchivo.files !== null && inputArchivo.files.length > 0) {
            archivoSeleccionado = inputArchivo.files[0];
        }
        return archivoSeleccionado;
    }

    function actualizarResumenArchivo() {
        let archivo = obtenerArchivoSeleccionado();
        if (contenedorArchivo !== null && nombrePdf !== null && detallePdf !== null) {
            if (archivo === null) {
                contenedorArchivo.classList.add("d-none");
                nombrePdf.textContent = "";
                detallePdf.textContent = "";
            } else {
                nombrePdf.textContent = archivo.name;
                detallePdf.textContent = "PDF · " + formatearTamano(archivo.size);
                contenedorArchivo.classList.remove("d-none");
            }
        }
    }

    function asignarArchivo(archivo) {
        if (esArchivoPdf(archivo) === false) {
            inputArchivo.value = "";
            actualizarResumenArchivo();
            mostrarError("Solo se admiten archivos en formato PDF (.pdf).");
        } else {
            try {
                let transferencia = new DataTransfer();
                transferencia.items.add(archivo);
                inputArchivo.files = transferencia.files;
                mostrarError("");
                actualizarResumenArchivo();
            } catch (e) {
                mostrarError("No se pudo adjuntar el archivo arrastrado. Pulsa en \"Elegir archivo PDF\"");
            }
        }
    }

    let contadorArrastre = 0;

    if (zonaArrastre !== null && inputArchivo !== null) {
        zonaArrastre.addEventListener("dragenter", function (evento) {
            evento.preventDefault();
            contadorArrastre = contadorArrastre + 1;
            zonaArrastre.classList.add("arrastrando");
        });

        zonaArrastre.addEventListener("dragover", function (evento) {
            evento.preventDefault();
            if (evento.dataTransfer !== null) {
                evento.dataTransfer.dropEffect = "copy";
            }
            zonaArrastre.classList.add("arrastrando");
        });

        zonaArrastre.addEventListener("dragleave", function (evento) {
            evento.preventDefault();
            contadorArrastre = Math.max(0, contadorArrastre - 1);
            if (contadorArrastre === 0) {
                zonaArrastre.classList.remove("arrastrando");
            }
        });

        zonaArrastre.addEventListener("drop", function (evento) {
            evento.preventDefault();
            contadorArrastre = 0;
            zonaArrastre.classList.remove("arrastrando");
            let archivos = null;
            if (evento.dataTransfer !== null) {
                archivos = evento.dataTransfer.files;
            }
            if (archivos !== null && archivos.length > 0) {
                asignarArchivo(archivos[0]);
            }
        });

        inputArchivo.addEventListener("change", function () {
            let archivo = obtenerArchivoSeleccionado();
            if (archivo !== null) {
                if (esArchivoPdf(archivo) === false) {
                    inputArchivo.value = "";
                    actualizarResumenArchivo();
                    mostrarError("Solo se admiten archivos en formato PDF (.pdf).");
                } else {
                    mostrarError("");
                }
            }
            actualizarResumenArchivo();
        });
    }

    if (btnQuitar !== null && inputArchivo !== null) {
        btnQuitar.addEventListener("click", function () {
            inputArchivo.value = "";
            mostrarError("");
            actualizarResumenArchivo();
        });
    }
});