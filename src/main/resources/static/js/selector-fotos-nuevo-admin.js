document.addEventListener("DOMContentLoaded", function () {

    let zonaArrastreFotos = document.getElementById("zonaArrastreFotos");
    let imagenesInput = document.getElementById("imagenesInput");
    let previsualizacionFotos = document.getElementById("previsualizacionFotos");
    let imagenPrincipalInput = document.getElementById("imagenPrincipal");
    let avisoFotos = document.getElementById("avisoFotos");

    if (zonaArrastreFotos && imagenesInput && previsualizacionFotos && imagenPrincipalInput && avisoFotos) {

        let archivosSeleccionados = [];
        let indiceImagenPrincipal = 0;
        let urlsPrevisualizacion = [];

        const TAMANO_MAXIMO_IMAGEN = 10 * 1024 * 1024;
        const TAMANO_MAXIMO_TOTAL = 49 * 1024 * 1024;

        let formulario = zonaArrastreFotos.closest("form");

        function formatoValido(archivo) {

            let formatosValidos = [
                "image/jpeg",
                "image/png",
                "image/webp"
            ];

            let extensionesValidas = [
                "jpg",
                "jpeg",
                "png",
                "webp"
            ];

            let extension = archivo.name.split(".").pop().toLowerCase();

            if (formatosValidos.includes(archivo.type) && extensionesValidas.includes(extension)) {
                return true;
            } else {
                return false;
            }
        }

        function archivoDuplicado(archivo) {

            let duplicado = false;

            for (let i = 0; i < archivosSeleccionados.length; i++) {

                let archivoExistente = archivosSeleccionados[i];

                if (archivo.name === archivoExistente.name &&
                    archivo.size === archivoExistente.size &&
                    archivo.lastModified === archivoExistente.lastModified) {

                    duplicado = true;
                }
            }

            return duplicado;
        }

        function obtenerTamanoTotal() {

            let tamanoTotal = 0;

            for (let i = 0; i < archivosSeleccionados.length; i++) {
                tamanoTotal += archivosSeleccionados[i].size;
            }

            return tamanoTotal;
        }

        function mostrarAviso(mensajes) {

            if (mensajes.length > 0) {
                avisoFotos.textContent = mensajes.join("\n");
                avisoFotos.style.whiteSpace = "pre-line";
                avisoFotos.classList.remove("d-none");
            }
        }

        function ocultarAviso() {

            avisoFotos.textContent = "";
            avisoFotos.classList.add("d-none");
        }

        function actualizarArchivosInput() {

            let transferencia = new DataTransfer();

            for (let i = 0; i < archivosSeleccionados.length; i++) {
                transferencia.items.add(archivosSeleccionados[i]);
            }

            imagenesInput.files = transferencia.files;

            if (archivosSeleccionados.length > 0) {
                imagenPrincipalInput.value = indiceImagenPrincipal;
            } else {
                imagenPrincipalInput.value = "";
            }
        }

        function actualizarPrevisualizacion() {

            for (let i = 0; i < urlsPrevisualizacion.length; i++) {
                URL.revokeObjectURL(urlsPrevisualizacion[i]);
            }

            urlsPrevisualizacion = [];
            previsualizacionFotos.innerHTML = "";

            if (archivosSeleccionados.length === 0) {

                previsualizacionFotos.classList.add("d-none");
                actualizarArchivosInput();

            } else {

                previsualizacionFotos.classList.remove("d-none");

                for (let i = 0; i < archivosSeleccionados.length; i++) {

                    let archivo = archivosSeleccionados[i];
                    let urlImagen = URL.createObjectURL(archivo);

                    urlsPrevisualizacion.push(urlImagen);

                    let tarjeta = document.createElement("div");
                    tarjeta.className = "position-relative flex-shrink-0 rounded-3 overflow-hidden";

                    tarjeta.style.width = "70px";
                    tarjeta.style.height = "62px";
                    tarjeta.style.cursor = "pointer";
                    tarjeta.style.boxSizing = "border-box";

                    if (i === indiceImagenPrincipal) {
                        tarjeta.style.border = "2px solid var(--color-principal-claro)";
                    } else {
                        tarjeta.style.border = "1px solid var(--color-gris)";
                    }

                    let imagen = document.createElement("img");
                    imagen.src = urlImagen;
                    imagen.alt = "Previsualización de " + archivo.name;
                    imagen.className = "w-100 h-100";
                    imagen.style.objectFit = "cover";

                    tarjeta.addEventListener("click", function () {
                        indiceImagenPrincipal = i;
                        actualizarPrevisualizacion();
                    });

                    if (i === indiceImagenPrincipal) {

                        let indicadorPrincipal = document.createElement("span");
                        indicadorPrincipal.className = "position-absolute bottom-0 start-0 w-100 text-center fw-semibold";
                        indicadorPrincipal.textContent = "Principal";
                        indicadorPrincipal.style.backgroundColor = "var(--color-principal-claro)";
                        indicadorPrincipal.style.color = "var(--color-principal-oscuro)";
                        indicadorPrincipal.style.fontSize = "9px";
                        indicadorPrincipal.style.lineHeight = "16px";

                        tarjeta.appendChild(indicadorPrincipal);
                    }

                    let botonEliminar = document.createElement("button");
                    botonEliminar.type = "button";
                    botonEliminar.className = "position-absolute top-0 end-0 border-0 d-flex align-items-center justify-content-center";
                    botonEliminar.style.backgroundColor = "var(--color-acento)";
                    botonEliminar.style.color = "var(--color-claro)";
                    botonEliminar.style.borderRadius = "4px";
                    botonEliminar.style.width = "16px";
                    botonEliminar.style.height = "16px";
                    botonEliminar.style.display = "flex";
                    botonEliminar.style.alignItems = "center";
                    botonEliminar.style.justifyContent = "center";
                    botonEliminar.style.cursor = "pointer";
                    botonEliminar.title = "Eliminar fotografía";
                    botonEliminar.setAttribute("aria-label", "Eliminar " + archivo.name);
                    botonEliminar.innerHTML = '<i class="bi bi-x" style="font-size: 11px;"></i>';

                    botonEliminar.addEventListener("click", function (evento) {

                        evento.stopPropagation();

                        archivosSeleccionados.splice(i, 1);

                        if (archivosSeleccionados.length === 0) {

                            indiceImagenPrincipal = 0;

                        } else {

                            if (i === indiceImagenPrincipal) {
                                indiceImagenPrincipal = 0;
                            } else {

                                if (i < indiceImagenPrincipal) {
                                    indiceImagenPrincipal--;
                                }
                            }
                        }

                        ocultarAviso();
                        actualizarPrevisualizacion();
                    });

                    tarjeta.appendChild(imagen);
                    tarjeta.appendChild(botonEliminar);
                    previsualizacionFotos.appendChild(tarjeta);
                }

                actualizarArchivosInput();
            }
        }

        function incorporarArchivos(nuevosArchivos) {

            let archivosInvalidos = 0;
            let archivosDuplicados = 0;
            let archivosDemasiadoGrandes = 0;
            let archivosQueSuperanTotal = 0;

            ocultarAviso();

            for (let i = 0; i < nuevosArchivos.length; i++) {

                let archivo = nuevosArchivos[i];

                if (!formatoValido(archivo)) {

                    archivosInvalidos++;

                } else {

                    if (archivo.size > TAMANO_MAXIMO_IMAGEN) {

                        archivosDemasiadoGrandes++;

                    } else {

                        if (archivoDuplicado(archivo)) {

                            archivosDuplicados++;

                        } else {

                            if (obtenerTamanoTotal() + archivo.size > TAMANO_MAXIMO_TOTAL) {

                                archivosQueSuperanTotal++;

                            } else {

                                archivosSeleccionados.push(archivo);
                            }
                        }
                    }
                }
            }

            if (archivosSeleccionados.length > 0) {

                if (indiceImagenPrincipal >= archivosSeleccionados.length) {
                    indiceImagenPrincipal = 0;
                }
            }

            actualizarPrevisualizacion();

            let mensajes = [];

            if (archivosInvalidos > 0) {
                mensajes.push(archivosInvalidos + " archivo(s) no añadido por formato no admitido");
            }

            if (archivosDemasiadoGrandes > 0) {
                mensajes.push(archivosDemasiadoGrandes + " archivo(s) no añadido por superar el límite de 10 MB por archivo");
            }

            if (archivosDuplicados > 0) {
                mensajes.push(archivosDuplicados + " archivo(s) no añadido por estar duplicado(s)");
            }

            if (archivosQueSuperanTotal > 0) {
                mensajes.push(archivosQueSuperanTotal + " archivo(s) no añadido por superar el límite total de 49 MB");
            }

            mostrarAviso(mensajes);
        }

        imagenesInput.addEventListener("change", function () {
            incorporarArchivos(Array.from(imagenesInput.files));
        });

        zonaArrastreFotos.addEventListener("dragover", function (evento) {

            evento.preventDefault();
            zonaArrastreFotos.classList.add("zona-arrastre-activa");
        });

        zonaArrastreFotos.addEventListener("dragleave", function (evento) {

            evento.preventDefault();
            zonaArrastreFotos.classList.remove("zona-arrastre-activa");
        });

        zonaArrastreFotos.addEventListener("drop", function (evento) {

            evento.preventDefault();
            zonaArrastreFotos.classList.remove("zona-arrastre-activa");

            incorporarArchivos(Array.from(evento.dataTransfer.files));
        });

        if (formulario) {

            formulario.addEventListener("submit", function (evento) {

                let tamanoTotal = obtenerTamanoTotal();
                let hayImagenDemasiadoGrande = false;

                for (let i = 0; i < archivosSeleccionados.length; i++) {

                    if (archivosSeleccionados[i].size > TAMANO_MAXIMO_IMAGEN) {
                        hayImagenDemasiadoGrande = true;
                    }
                }

                if (hayImagenDemasiadoGrande || tamanoTotal > TAMANO_MAXIMO_TOTAL) {

                    evento.preventDefault();

                    let mensajes = [];

                    if (hayImagenDemasiadoGrande) {
                        mensajes.push("Hay imágenes que superan el límite de 10 MB por archivo");
                    }

                    if (tamanoTotal > TAMANO_MAXIMO_TOTAL) {
                        mensajes.push("El tamaño total de las imágenes supera los 49 MB");
                    }

                    mostrarAviso(mensajes);
                    avisoFotos.scrollIntoView({behavior: "smooth", block: "center"});
                }
            });
        }

        actualizarPrevisualizacion();
    }
});
