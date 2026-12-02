document.addEventListener("DOMContentLoaded", function () {

    let zonaArrastreFotos = document.getElementById("zonaArrastreFotos");
    let imagenesInput = document.getElementById("imagenesInput");
    let previsualizacionFotos = document.getElementById("previsualizacionFotos");
    let imagenPrincipalInput = document.getElementById("imagenPrincipal");
    let avisoFotos = document.getElementById("avisoFotos");
    let fotosExistentes = document.getElementById("fotosExistentes");
    let imagenesAEliminarInput = document.getElementById("imagenesAEliminar");
    let ordenImagenesInput = document.getElementById("ordenImagenes");
    let plantillaTarjetaFoto = document.getElementById("plantillaTarjetaFoto");
    let botonOrganizarFotos = document.getElementById("abrirOrganizadorFotos");
    let modalOrganizadorFotos = document.getElementById("modalOrganizadorFotos");
    let fotoPrincipalOrganizador = document.getElementById("fotoPrincipalOrganizador");
    let listaFotosOrganizador = document.getElementById("listaFotosOrganizador");
    let organizadorFotos = null;
    let contenedorFotosNuevas = document.getElementById("contenedorFotosNuevas");

    if (botonOrganizarFotos !== null && modalOrganizadorFotos !== null) {

        organizadorFotos = new bootstrap.Modal(modalOrganizadorFotos);

        botonOrganizarFotos.addEventListener("click", function () {
            organizadorFotos.show();
        });
    }

    if (zonaArrastreFotos &&
        imagenesInput &&
        previsualizacionFotos &&
        imagenPrincipalInput &&
        avisoFotos) {

        let archivosSeleccionados = [];
        let urlsPrevisualizacion = [];
        let imagenesMarcadasEliminar = [];
        let ordenFotosOrganizador = [];
        let archivosMarcadosEliminar = [];

        function actualizarEstadoVisualTarjeta(tarjeta, eliminada) {

            if (eliminada) {
                tarjeta.style.opacity = "0.35";
                tarjeta.style.filter = "grayscale(1)";
            } else {
                tarjeta.style.opacity = "1";
                tarjeta.style.filter = "none";
            }

            let indicadorPrincipal = tarjeta.querySelector("[data-foto-principal]");

            if (indicadorPrincipal !== null) {

                if (eliminada) {
                    indicadorPrincipal.classList.add("d-none");
                } else {

                    let esPrincipal = ordenFotosOrganizador[0] === tarjeta.dataset.claveFoto;

                    if (esPrincipal) {
                        indicadorPrincipal.classList.remove("d-none");
                    } else {
                        indicadorPrincipal.classList.add("d-none");
                    }
                }
            }
        }

        function actualizarEstadoTarjeta(tarjeta, eliminada) {

            actualizarEstadoVisualTarjeta(tarjeta, eliminada);

            let botonEliminar = tarjeta.querySelector("[data-eliminar-imagen]");
            let botonRestaurar = tarjeta.querySelector("[data-restaurar-imagen]");

            if (botonEliminar !== null && botonRestaurar !== null) {

                if (eliminada) {
                    botonEliminar.classList.add("d-none");
                    botonRestaurar.classList.remove("d-none");
                } else {
                    botonEliminar.classList.remove("d-none");
                    botonRestaurar.classList.add("d-none");
                }
            }
        }

        function marcadaParaEliminar(tarjeta) {

            let eliminada = false;

            if (tarjeta.dataset.tipoFoto === "guardada") {
                eliminada = imagenesMarcadasEliminar.includes(tarjeta.dataset.imagenId);
            } else {
                eliminada = archivosMarcadosEliminar.includes(tarjeta.dataset.claveFoto);
            }

            return eliminada;
        }

        function obtenerTarjetaOriginal(claveFoto) {

            let tarjetas = obtenerTarjetasFotos();
            let tarjetaEncontrada = null;

            for (let i = 0; i < tarjetas.length; i++) {

                if (tarjetas[i].dataset.claveFoto === claveFoto) {
                    tarjetaEncontrada = tarjetas[i];
                }
            }

            return tarjetaEncontrada;
        }

        function cargarFotosExistentes() {

            if (fotosExistentes !== null && plantillaTarjetaFoto !== null) {

                let datosFotos = fotosExistentes.querySelectorAll("[data-foto-existente]");

                for (let i = 0; i < datosFotos.length; i++) {

                    let datosFoto = datosFotos[i];

                    let tarjeta = plantillaTarjetaFoto.content.firstElementChild.cloneNode(true);

                    tarjeta.dataset.imagenId = datosFoto.dataset.imagenId;
                    tarjeta.dataset.tipoFoto = "guardada";
                    tarjeta.dataset.claveFoto = "guardada-" + datosFoto.dataset.imagenId;
                    tarjeta.style.cursor = "default";

                    let imagen = tarjeta.querySelector("[data-foto-imagen]");
                    imagen.src = datosFoto.dataset.src;
                    imagen.alt = datosFoto.dataset.alt;

                    let indicadorPrincipal = tarjeta.querySelector("[data-foto-principal]");
                    let botonEliminar = tarjeta.querySelector("[data-eliminar-imagen]");
                    let botonRestaurar = tarjeta.querySelector("[data-restaurar-imagen]");

                    if (indicadorPrincipal !== null) {
                        indicadorPrincipal.classList.add("d-none");
                    }

                    if (botonEliminar !== null) {
                        botonEliminar.classList.add("d-none");
                    }

                    if (botonRestaurar !== null) {
                        botonRestaurar.classList.add("d-none");
                    }

                    tarjeta.style.border = "1px solid var(--color-gris)";

                    fotosExistentes.replaceChild(tarjeta, datosFoto);
                }
            }
        }

        function obtenerTarjetasFotos() {

            let tarjetas = [];

            if (fotosExistentes !== null) {
                tarjetas.push(...fotosExistentes.querySelectorAll("[data-tarjeta-foto]"));
            }

            tarjetas.push(...previsualizacionFotos.querySelectorAll("[data-tarjeta-foto]"));

            return tarjetas;
        }

        function actualizarOrdenImagenesInput() {

            if (ordenImagenesInput !== null) {

                let orden = [];

                for (let i = 0; i < ordenFotosOrganizador.length; i++) {

                    let claveFoto = ordenFotosOrganizador[i];
                    let tarjeta = obtenerTarjetaOriginal(claveFoto);

                    if (tarjeta !== null) {

                        let eliminada = marcadaParaEliminar(tarjeta);

                        if (!eliminada) {
                            orden.push(claveFoto);
                        }
                    }
                }

                ordenImagenesInput.value = orden.join(",");
            }
        }

        function actualizarIndicadorPrincipalPrevisualizacion() {

            let tarjetas = previsualizacionFotos.querySelectorAll("[data-tarjeta-foto]");
            let clavePrincipal = ordenFotosOrganizador[0];

            for (let i = 0; i < tarjetas.length; i++) {

                let tarjeta = tarjetas[i];
                let esPrincipal = tarjeta.dataset.claveFoto === clavePrincipal;
                let eliminada = marcadaParaEliminar(tarjeta);

                let indicadorPrincipal = tarjeta.querySelector("[data-foto-principal]");

                if (esPrincipal && !eliminada) {
                    tarjeta.style.border = "2px solid var(--color-gris-claro)";
                } else {
                    tarjeta.style.border = "1px solid var(--color-gris)";
                }

                if (indicadorPrincipal !== null) {

                    if (esPrincipal && !eliminada) {
                        indicadorPrincipal.classList.remove("d-none");
                    } else {
                        indicadorPrincipal.classList.add("d-none");
                    }
                }
            }
        }

        function cargarFotosOrganizador() {

            if (fotoPrincipalOrganizador !== null && listaFotosOrganizador !== null) {

                fotoPrincipalOrganizador.style.width = "100%";
                fotoPrincipalOrganizador.style.height = "230px";
                fotoPrincipalOrganizador.style.minHeight = "230px";
                fotoPrincipalOrganizador.style.boxSizing = "border-box";
                fotoPrincipalOrganizador.style.margin = "0 auto";

                fotoPrincipalOrganizador.innerHTML = "";
                listaFotosOrganizador.innerHTML = "";

                let tarjetas = obtenerTarjetasFotos();
                let clavesActuales = [];

                for (let i = 0; i < tarjetas.length; i++) {
                    clavesActuales.push(tarjetas[i].dataset.claveFoto);
                }

                let nuevoOrden = [];

                for (let i = 0; i < ordenFotosOrganizador.length; i++) {

                    let clave = ordenFotosOrganizador[i];

                    if (clavesActuales.includes(clave)) {
                        nuevoOrden.push(clave);
                    }
                }

                ordenFotosOrganizador = nuevoOrden;

                for (let i = 0; i < clavesActuales.length; i++) {

                    if (!ordenFotosOrganizador.includes(clavesActuales[i])) {
                        ordenFotosOrganizador.push(clavesActuales[i]);
                    }
                }

                let tarjetasOrdenadas = [];

                for (let i = 0; i < ordenFotosOrganizador.length; i++) {

                    for (let j = 0; j < tarjetas.length; j++) {

                        if (tarjetas[j].dataset.claveFoto === ordenFotosOrganizador[i]) {
                            tarjetasOrdenadas.push(tarjetas[j]);
                        }
                    }
                }

                if (tarjetasOrdenadas.length === 0) {
                    fotoPrincipalOrganizador.textContent = "No hay fotografías";
                }

                let clavePrincipal = null;

                for (let i = 0; i < tarjetasOrdenadas.length && clavePrincipal === null; i++) {

                    let eliminada = marcadaParaEliminar(tarjetasOrdenadas[i]);

                    if (!eliminada) {
                        clavePrincipal = tarjetasOrdenadas[i].dataset.claveFoto;
                    }
                }

                for (let i = 0; i < tarjetasOrdenadas.length; i++) {

                    let tarjetaOriginal = tarjetasOrdenadas[i];
                    let copia = tarjetaOriginal.cloneNode(true);
                    let indicadorPrincipal = copia.querySelector("[data-foto-principal]");

                    let eliminada = marcadaParaEliminar(tarjetaOriginal);
                    let esPrincipal = tarjetaOriginal.dataset.claveFoto === clavePrincipal;

                    copia.draggable = !eliminada;

                    if (eliminada) {
                        copia.style.cursor = "default";
                    } else {
                        copia.style.cursor = "grab";
                    }

                    if (indicadorPrincipal !== null) {

                        if (esPrincipal) {
                            indicadorPrincipal.classList.remove("d-none");
                        } else {
                            indicadorPrincipal.classList.add("d-none");
                        }
                    }

                    actualizarEstadoTarjeta(copia, eliminada);

                    if (esPrincipal) {

                        copia.style.cursor = "grab";
                        copia.style.width = "auto";
                        copia.style.height = "100%";
                        copia.style.maxWidth = "100%";
                        copia.style.maxHeight = "100%";

                        let imagenPrincipal = copia.querySelector("[data-foto-imagen]");

                        if (imagenPrincipal !== null) {
                            imagenPrincipal.style.width = "auto";
                            imagenPrincipal.style.height = "100%";
                            imagenPrincipal.style.maxWidth = "100%";
                            imagenPrincipal.style.maxHeight = "100%";
                            imagenPrincipal.style.objectFit = "contain";
                        }

                        fotoPrincipalOrganizador.appendChild(copia);

                    } else {

                        listaFotosOrganizador.appendChild(copia);
                    }
                }

                actualizarOrdenImagenesInput();
            }
        }

        let fotoArrastradaKey = null;

        function configurarArrastreFotos(contenedor) {

            if (contenedor !== null) {

                contenedor.addEventListener("dragstart", function (evento) {

                    let tarjeta = evento.target.closest("[data-tarjeta-foto]");

                    if (tarjeta !== null && !marcadaParaEliminar(tarjeta)) {

                        fotoArrastradaKey = tarjeta.dataset.claveFoto;

                        evento.dataTransfer.effectAllowed = "move";
                        evento.dataTransfer.setData("text/plain", fotoArrastradaKey);

                    } else {

                        evento.preventDefault();
                        fotoArrastradaKey = null;
                    }
                });

                contenedor.addEventListener("dragover", function (evento) {

                    let tarjetaDestino = evento.target.closest("[data-tarjeta-foto]");

                    if (tarjetaDestino === null || !marcadaParaEliminar(tarjetaDestino)) {

                        evento.preventDefault();
                        evento.dataTransfer.dropEffect = "move";

                    } else {

                        evento.dataTransfer.dropEffect = "none";
                    }
                });

                contenedor.addEventListener("drop", function (evento) {

                    let claveArrastrada = evento.dataTransfer.getData("text/plain");

                    if (claveArrastrada === "") {
                        claveArrastrada = fotoArrastradaKey;
                    }

                    if (claveArrastrada !== null) {

                        let indiceOrigen = ordenFotosOrganizador.indexOf(claveArrastrada);
                        let tarjetaArrastrada = obtenerTarjetaOriginal(claveArrastrada);
                        let tarjetaDestino = evento.target.closest("[data-tarjeta-foto]");

                        let origenValido = indiceOrigen !== -1 &&
                            tarjetaArrastrada !== null &&
                            !marcadaParaEliminar(tarjetaArrastrada);

                        let destinoValido = tarjetaDestino === null ||
                            !marcadaParaEliminar(tarjetaDestino);

                        if (origenValido && destinoValido) {

                            evento.preventDefault();

                            let indiceDestino = -1;
                            let colocarDespues = false;

                            if (contenedor === fotoPrincipalOrganizador) {

                                indiceDestino = 0;

                            } else if (tarjetaDestino !== null) {

                                let claveDestino = tarjetaDestino.dataset.claveFoto;
                                indiceDestino = ordenFotosOrganizador.indexOf(claveDestino);

                                let rectangulo = tarjetaDestino.getBoundingClientRect();

                                colocarDespues = evento.clientX >
                                    rectangulo.left + rectangulo.width / 2;

                            } else {

                                indiceDestino = ordenFotosOrganizador.length - 1;
                                colocarDespues = true;
                            }

                            let nuevaOrden = [...ordenFotosOrganizador];

                            nuevaOrden.splice(indiceOrigen, 1);

                            if (contenedor === fotoPrincipalOrganizador) {

                                nuevaOrden.unshift(claveArrastrada);

                            } else {

                                if (tarjetaDestino !== null) {

                                    let claveDestino = tarjetaDestino.dataset.claveFoto;
                                    indiceDestino = nuevaOrden.indexOf(claveDestino);

                                    if (indiceDestino !== -1 && colocarDespues) {
                                        indiceDestino++;
                                    }

                                } else {

                                    indiceDestino = nuevaOrden.length;
                                }

                                nuevaOrden.splice(indiceDestino, 0, claveArrastrada);
                            }

                            ordenFotosOrganizador = nuevaOrden;

                            cargarFotosOrganizador();
                            actualizarPrevisualizacion();
                        }
                    }
                });

                contenedor.addEventListener("dragend", function () {
                    fotoArrastradaKey = null;
                });
            }
        }

        configurarArrastreFotos(fotoPrincipalOrganizador);
        configurarArrastreFotos(listaFotosOrganizador);

        function gestionarEliminacionFoto(evento) {

            let botonEliminar = evento.target.closest("[data-eliminar-imagen]");
            let botonRestaurar = evento.target.closest("[data-restaurar-imagen]");

            if (botonEliminar !== null || botonRestaurar !== null) {

                let botonPulsado = botonEliminar;

                if (botonRestaurar !== null) {
                    botonPulsado = botonRestaurar;
                }

                let tarjeta = botonPulsado.closest("[data-tarjeta-foto]");

                if (tarjeta !== null) {

                    let claveFoto = tarjeta.dataset.claveFoto;
                    let tarjetaOriginal = obtenerTarjetaOriginal(claveFoto);

                    if (tarjetaOriginal !== null) {

                        let eliminada = false;

                        if (botonEliminar !== null) {
                            eliminada = true;
                        }

                        if (tarjeta.dataset.tipoFoto === "guardada") {

                            let imagenId = tarjeta.dataset.imagenId;

                            if (eliminada) {

                                if (!imagenesMarcadasEliminar.includes(imagenId)) {
                                    imagenesMarcadasEliminar.push(imagenId);
                                }

                            } else {

                                let indice = imagenesMarcadasEliminar.indexOf(imagenId);

                                if (indice !== -1) {
                                    imagenesMarcadasEliminar.splice(indice, 1);
                                }
                            }

                            imagenesAEliminarInput.value = imagenesMarcadasEliminar.join(",");

                        } else {

                            if (eliminada) {

                                if (!archivosMarcadosEliminar.includes(claveFoto)) {
                                    archivosMarcadosEliminar.push(claveFoto);
                                }

                            } else {

                                let indice = archivosMarcadosEliminar.indexOf(claveFoto);

                                if (indice !== -1) {
                                    archivosMarcadosEliminar.splice(indice, 1);
                                }
                            }
                        }

                        let nuevaPrincipal = null;
                        let indice = 0;

                        while (indice < ordenFotosOrganizador.length && nuevaPrincipal === null) {

                            let clave = ordenFotosOrganizador[indice];
                            let tarjetaOrdenada = obtenerTarjetaOriginal(clave);

                            if (tarjetaOrdenada !== null) {

                                let estaEliminada = marcadaParaEliminar(tarjetaOrdenada);

                                if (!estaEliminada) {
                                    nuevaPrincipal = clave;
                                }
                            }

                            indice++;
                        }

                        if (nuevaPrincipal !== null) {

                            let nuevoOrden = [];

                            for (let i = 0; i < ordenFotosOrganizador.length; i++) {

                                let clave = ordenFotosOrganizador[i];

                                if (clave !== nuevaPrincipal) {
                                    nuevoOrden.push(clave);
                                }
                            }

                            nuevoOrden.unshift(nuevaPrincipal);
                            ordenFotosOrganizador = nuevoOrden;
                        }

                        actualizarEstadoVisualTarjeta(tarjetaOriginal, eliminada);
                        actualizarEstadoTarjeta(tarjeta, eliminada);

                        if (tarjeta.dataset.tipoFoto === "nueva") {
                            actualizarPrevisualizacion();
                        }

                        actualizarArchivosInput();
                        cargarFotosOrganizador();
                    }
                }
            }
        }

        if (fotoPrincipalOrganizador !== null) {
            fotoPrincipalOrganizador.addEventListener("click", gestionarEliminacionFoto);
        }

        if (listaFotosOrganizador !== null) {
            listaFotosOrganizador.addEventListener("click", gestionarEliminacionFoto);
        }

        if (modalOrganizadorFotos !== null) {

            modalOrganizadorFotos.addEventListener("shown.bs.modal", function () {
                cargarFotosOrganizador();
            });
        }

        cargarFotosExistentes();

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
            let valido = false;

            if (formatosValidos.includes(archivo.type) &&
                extensionesValidas.includes(extension)) {

                valido = true;
            }

            return valido;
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

            let tarjetas = obtenerTarjetasFotos();
            let clavesActuales = [];

            for (let i = 0; i < tarjetas.length; i++) {
                clavesActuales.push(tarjetas[i].dataset.claveFoto);
            }

            let nuevoOrden = [];

            for (let i = 0; i < ordenFotosOrganizador.length; i++) {

                let clave = ordenFotosOrganizador[i];

                if (clavesActuales.includes(clave)) {
                    nuevoOrden.push(clave);
                }
            }

            ordenFotosOrganizador = nuevoOrden;

            for (let i = 0; i < clavesActuales.length; i++) {

                if (!ordenFotosOrganizador.includes(clavesActuales[i])) {
                    ordenFotosOrganizador.push(clavesActuales[i]);
                }
            }

            let transferencia = new DataTransfer();
            let indicePrincipalReal = -1;

            for (let i = 0; i < ordenFotosOrganizador.length; i++) {

                let claveFoto = ordenFotosOrganizador[i];
                let tarjeta = obtenerTarjetaOriginal(claveFoto);

                if (tarjeta !== null && tarjeta.dataset.tipoFoto === "nueva") {

                    if (!archivosMarcadosEliminar.includes(claveFoto)) {

                        let indiceArchivo = Number(tarjeta.dataset.indiceArchivo);
                        let archivo = archivosSeleccionados[indiceArchivo];

                        if (archivo !== undefined) {

                            if (claveFoto === ordenFotosOrganizador[0]) {
                                indicePrincipalReal = transferencia.items.length;
                            }

                            transferencia.items.add(archivo);
                        }
                    }
                }
            }

            imagenesInput.files = transferencia.files;
            imagenPrincipalInput.value = indicePrincipalReal;

            actualizarOrdenImagenesInput();
            actualizarIndicadorPrincipalPrevisualizacion();
        }

        function actualizarPrevisualizacion() {

            for (let i = 0; i < urlsPrevisualizacion.length; i++) {
                URL.revokeObjectURL(urlsPrevisualizacion[i]);
            }

            urlsPrevisualizacion = [];
            previsualizacionFotos.innerHTML = "";

            if (archivosSeleccionados.length === 0) {

                contenedorFotosNuevas.classList.add("d-none");
                actualizarArchivosInput();

            } else {

                contenedorFotosNuevas.classList.remove("d-none");

                for (let i = 0; i < archivosSeleccionados.length; i++) {

                    let archivo = archivosSeleccionados[i];

                    let claveFoto = "nueva-" + archivo.name + "-" +
                        archivo.size + "-" + archivo.lastModified;

                    let eliminada = archivosMarcadosEliminar.includes(claveFoto);
                    let urlImagen = URL.createObjectURL(archivo);

                    urlsPrevisualizacion.push(urlImagen);

                    let tarjeta = plantillaTarjetaFoto.content.firstElementChild.cloneNode(true);

                    tarjeta.dataset.tipoFoto = "nueva";
                    tarjeta.dataset.claveFoto = claveFoto;
                    tarjeta.dataset.indiceArchivo = i;

                    tarjeta.style.cursor = "default";

                    let imagen = tarjeta.querySelector("[data-foto-imagen]");
                    imagen.src = urlImagen;
                    imagen.alt = "Previsualización de " + archivo.name;

                    let botonEliminar = tarjeta.querySelector("[data-eliminar-imagen]");
                    let botonRestaurar = tarjeta.querySelector("[data-restaurar-imagen]");

                    if (botonEliminar !== null) {
                        botonEliminar.classList.add("d-none");
                    }

                    if (botonRestaurar !== null) {
                        botonRestaurar.classList.add("d-none");
                    }

                    actualizarEstadoVisualTarjeta(tarjeta, eliminada);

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
                let existeImagenDemasiadoGrande = false;

                for (let i = 0; i < archivosSeleccionados.length; i++) {

                    if (archivosSeleccionados[i].size > TAMANO_MAXIMO_IMAGEN) {
                        existeImagenDemasiadoGrande = true;
                    }
                }

                if (existeImagenDemasiadoGrande || tamanoTotal > TAMANO_MAXIMO_TOTAL) {

                    evento.preventDefault();

                    let mensajes = [];

                    if (existeImagenDemasiadoGrande) {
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