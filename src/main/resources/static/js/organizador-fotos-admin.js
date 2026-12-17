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

    if (zonaArrastreFotos && imagenesInput && previsualizacionFotos && imagenPrincipalInput && avisoFotos) {
        let archivosSeleccionados = [];
        let urlsPrevisualizacion = [];
        let imagenesMarcadasEliminar = [];
        let ordenFotosOrganizador = [];
        let archivosMarcadosEliminar = [];
        let ignorarCambioInput = false;

        let TAMANO_MAXIMO_IMAGEN = 10 * 1024 * 1024;
        let TAMANO_MAXIMO_TOTAL = 49 * 1024 * 1024;
        let formulario = zonaArrastreFotos.closest("form");
        let claveBorradorFormulario = obtenerClaveBorrador(formulario);

        function obtenerClaveBorrador(formElemento) {
            let partes = ["tinkuy.fotos.borrador"];
            let ruta = "";
            if (window.location.pathname) {
                ruta = window.location.pathname;
            }
            let consulta = "";
            if (window.location.search) {
                consulta = window.location.search;
            }

            if (ruta !== "") {
                partes.push("ruta:" + ruta);
            }
            if (consulta !== "") {
                partes.push("consulta:" + consulta);
            }

            if (formElemento !== null) {
                let accion = formElemento.getAttribute("action");
                if (accion && accion.trim() !== "") {
                    partes.push("action:" + accion.trim());
                }
                if (formElemento.id && formElemento.id.trim() !== "") {
                    partes.push("id:" + formElemento.id.trim());
                }
                let nombreForm = formElemento.getAttribute("name");
                if (nombreForm && nombreForm.trim() !== "") {
                    partes.push("name:" + nombreForm.trim());
                }
            }

            if (fotosExistentes !== null && fotosExistentes.querySelectorAll("[data-foto-existente]").length > 0) {
                partes.push("modo:edicion");
            } else {
                partes.push("modo:alta");
            }

            let clave = partes.join("|");
            return clave;
        }

        function abrirBaseBorradores() {
            let promesa = new Promise(function (resolve, reject) {
                if (!window.indexedDB) {
                    reject(new Error("IndexedDB no disponible"));
                } else {
                    let peticion = window.indexedDB.open("tinkuyBorradoresFotosV2", 1);
                    peticion.onupgradeneeded = function (evento) {
                        let db = evento.target.result;
                        if (!db.objectStoreNames.contains("borradores")) {
                            db.createObjectStore("borradores", {keyPath: "clave"});
                        }
                    };
                    peticion.onsuccess = function (evento) {
                        resolve(evento.target.result);
                    };
                    peticion.onerror = function () {
                        reject(peticion.error);
                    };
                }
            });
            return promesa;
        }

        function copiarArchivoAMemoria(archivo) {
            let promesa = archivo.arrayBuffer().then(function (contenido) {
                let registro = {
                    name: archivo.name,
                    type: archivo.type,
                    lastModified: archivo.lastModified,
                    buffer: contenido
                };
                return registro;
            }).catch(function () {
                return null;
            });
            return promesa;
        }

        function guardarBorradorFotosEnBd(clave, archivos) {
            let copias = [];
            for (let archivo of archivos) {
                copias.push(copiarArchivoAMemoria(archivo));
            }
            let promesa = Promise.all(copias).then(function (registrosBrutos) {
                let registros = [];
                for (let registro of registrosBrutos) {
                    if (registro !== null) {
                        registros.push(registro);
                    }
                }
                let resultadoPromesa = null;
                if (registros.length > 0) {
                    resultadoPromesa = abrirBaseBorradores().then(function (db) {
                        return new Promise(function (resolve, reject) {
                            let tx = db.transaction("borradores", "readwrite");
                            let almacen = tx.objectStore("borradores");
                            almacen.put({
                                clave: clave,
                                actualizadoEn: Date.now(),
                                archivos: registros
                            });
                            tx.oncomplete = function () {
                                db.close();
                                resolve();
                            };
                            tx.onerror = function () {
                                db.close();
                                reject(tx.error);
                            };
                        });
                    });
                }
                return resultadoPromesa;
            }).catch(function () {
            });
            return promesa;
        }

        function leerBorradorFotosEnBd(clave) {
            let promesa = abrirBaseBorradores().then(function (db) {
                return new Promise(function (resolve, reject) {
                    let tx = db.transaction("borradores", "readonly");
                    let almacen = tx.objectStore("borradores");
                    let peticion = almacen.get(clave);
                    peticion.onsuccess = function () {
                        let dato = peticion.result;
                        db.close();
                        let archivosReconstruidos = [];
                        if (dato && dato.archivos) {
                            for (let item of dato.archivos) {
                                if (item && item.buffer) {
                                    let tipoArchivo = "application/octet-stream";
                                    if (item.type) {
                                        tipoArchivo = item.type;
                                    }
                                    let fechaMod = Date.now();
                                    if (item.lastModified) {
                                        fechaMod = item.lastModified;
                                    }
                                    let archivoFile = new File([item.buffer], item.name, {
                                        type: tipoArchivo,
                                        lastModified: fechaMod
                                    });
                                    archivosReconstruidos.push(archivoFile);
                                }
                            }
                        }
                        resolve(archivosReconstruidos);
                    };
                    peticion.onerror = function () {
                        db.close();
                        reject(peticion.error);
                    };
                });
            }).catch(function () {
                let vacio = [];
                return vacio;
            });
            return promesa;
        }

        function borrarBorradorFotosEnBd(clave) {
            let promesa = abrirBaseBorradores().then(function (db) {
                return new Promise(function (resolve, reject) {
                    let tx = db.transaction("borradores", "readwrite");
                    let almacen = tx.objectStore("borradores");
                    almacen.delete(clave);
                    tx.oncomplete = function () {
                        db.close();
                        resolve();
                    };
                    tx.onerror = function () {
                        db.close();
                        reject(tx.error);
                    };
                });
            }).catch(function () {
            });
            return promesa;
        }

        let VIGENCIA_ENVIO_MS = 10 * 60 * 1000;

        function claveEnvio() {
            let clave = "tinkuy.fotos.enviado|" + claveBorradorFormulario;
            return clave;
        }

        function marcarEnvio() {
            try {
                window.sessionStorage.setItem(claveEnvio(), String(Date.now()));
            } catch (e) {
            }
        }

        function borrarMarcaEnvio() {
            try {
                window.sessionStorage.removeItem(claveEnvio());
            } catch (e) {
            }
        }

        function claveEstado() {
            let clave = "tinkuy.fotos.estado|" + claveBorradorFormulario;
            return clave;
        }

        function guardarEstadoSesion() {
            try {
                window.sessionStorage.setItem(claveEstado(), JSON.stringify({
                    orden: ordenFotosOrganizador.slice(),
                    eliminadasGuardadas: imagenesMarcadasEliminar.slice(),
                    eliminadasNuevas: archivosMarcadosEliminar.slice()
                }));
            } catch (e) {
            }
        }

        function leerEstadoSesion() {
            let estado = null;
            try {
                let texto = window.sessionStorage.getItem(claveEstado());
                if (texto !== null) {
                    estado = JSON.parse(texto);
                }
            } catch (e) {
                estado = null;
            }
            return estado;
        }

        function borrarEstadoSesion() {
            try {
                window.sessionStorage.removeItem(claveEstado());
            } catch (e) {
            }
        }

        function aplicarEstadoGuardado(estado) {
            if (estado !== null && typeof estado === "object") {
                if (Array.isArray(estado.orden)) {
                    ordenFotosOrganizador = estado.orden.slice();
                }
                if (Array.isArray(estado.eliminadasNuevas)) {
                    archivosMarcadosEliminar = estado.eliminadasNuevas.slice();
                }
                if (Array.isArray(estado.eliminadasGuardadas) && fotosExistentes !== null) {
                    let idsExistentes = [];
                    let tarjetasExistentes = fotosExistentes.querySelectorAll("[data-tarjeta-foto]");
                    for (let tarjeta of tarjetasExistentes) {
                        idsExistentes.push(tarjeta.dataset.imagenId);
                    }
                    imagenesMarcadasEliminar = [];
                    for (let id of estado.eliminadasGuardadas) {
                        if (listaContiene(idsExistentes, String(id))) {
                            imagenesMarcadasEliminar.push(String(id));
                        }
                    }
                    if (imagenesAEliminarInput !== null) {
                        imagenesAEliminarInput.value = imagenesMarcadasEliminar.join(",");
                    }
                    for (let tarjeta of tarjetasExistentes) {
                        actualizarEstadoVisualTarjeta(tarjeta, marcadaParaEliminar(tarjeta));
                    }
                }
            }
        }

        function hayEnvioReciente() {
            let reciente = false;
            try {
                let valor = window.sessionStorage.getItem(claveEnvio());
                if (valor !== null) {
                    let instante = Number(valor);
                    if (!isNaN(instante) && Date.now() - instante < VIGENCIA_ENVIO_MS) {
                        reciente = true;
                    }
                }
            } catch (e) {
            }
            return reciente;
        }

        function vieneDelMismoFormulario() {
            let mismo = false;
            try {
                if (document.referrer) {
                    let origen = new URL(document.referrer);
                    if (origen.origin === window.location.origin && origen.pathname === window.location.pathname) {
                        mismo = true;
                    }
                }
            } catch (e) {
            }
            return mismo;
        }

        function formularioTieneErroresServidor() {
            let hayError = false;
            if (formulario !== null) {
                let alertaGlobal = formulario.querySelector(".alerta-problema[role='alert']:not(#avisoFotos)");
                if (alertaGlobal !== null) {
                    hayError = true;
                }
                let mensajesError = formulario.querySelectorAll(".mensaje-error-campo");
                for (let msg of mensajesError) {
                    let oculto = false;
                    if (msg.hidden || msg.closest("[hidden], .d-none") !== null) {
                        oculto = true;
                    }
                    if (!oculto && msg.textContent && msg.textContent.trim() !== "") {
                        hayError = true;
                    }
                }
                let camposInvalidos = formulario.querySelectorAll("[aria-invalid='true'], .campo-error");
                if (camposInvalidos.length > 0) {
                    hayError = true;
                }
            }
            return hayError;
        }

        function limpiarEstadoFotosNuevas() {
            for (let urlPrevia of urlsPrevisualizacion) {
                URL.revokeObjectURL(urlPrevia);
            }
            urlsPrevisualizacion = [];
            archivosSeleccionados = [];
            imagenesMarcadasEliminar = [];
            archivosMarcadosEliminar = [];
            ordenFotosOrganizador = [];
            imagenesInput.value = "";
            if (imagenesAEliminarInput !== null) {
                imagenesAEliminarInput.value = "";
            }
            if (ordenImagenesInput !== null) {
                ordenImagenesInput.value = "";
            }
            imagenPrincipalInput.value = "0";
            previsualizacionFotos.innerHTML = "";
            if (contenedorFotosNuevas !== null) {
                contenedorFotosNuevas.classList.add("d-none");
            }
            ocultarAviso();
        }

        function listaContiene(lista, elemento) {
            let encontrada = false;
            for (let item of lista) {
                if (item === elemento) {
                    encontrada = true;
                }
            }
            return encontrada;
        }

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
                    if (ordenFotosOrganizador[0] === tarjeta.dataset.claveFoto) {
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
                eliminada = listaContiene(imagenesMarcadasEliminar, tarjeta.dataset.imagenId);
            } else {
                eliminada = listaContiene(archivosMarcadosEliminar, tarjeta.dataset.claveFoto);
            }
            return eliminada;
        }

        function obtenerTarjetasFotos() {
            let tarjetas = [];
            if (fotosExistentes !== null) {
                let existentes = fotosExistentes.querySelectorAll("[data-tarjeta-foto]");
                for (let item of existentes) {
                    tarjetas.push(item);
                }
            }
            let nuevas = previsualizacionFotos.querySelectorAll("[data-tarjeta-foto]");
            for (let item of nuevas) {
                tarjetas.push(item);
            }
            return tarjetas;
        }

        function obtenerTarjetaOriginal(claveFoto) {
            let tarjetas = obtenerTarjetasFotos();
            let tarjetaEncontrada = null;
            for (let tarjeta of tarjetas) {
                if (tarjeta.dataset.claveFoto === claveFoto) {
                    tarjetaEncontrada = tarjeta;
                }
            }
            return tarjetaEncontrada;
        }

        function cargarFotosExistentes() {
            if (fotosExistentes !== null && plantillaTarjetaFoto !== null) {
                let datosFotos = fotosExistentes.querySelectorAll("[data-foto-existente]");
                for (let datosFoto of datosFotos) {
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

        function actualizarOrdenImagenesInput() {
            if (ordenImagenesInput !== null) {
                let orden = [];
                for (let claveFoto of ordenFotosOrganizador) {
                    let tarjeta = obtenerTarjetaOriginal(claveFoto);
                    if (tarjeta !== null && marcadaParaEliminar(tarjeta) === false) {
                        orden.push(claveFoto);
                    }
                }
                ordenImagenesInput.value = orden.join(",");
            }
        }

        function actualizarIndicadorPrincipalPrevisualizacion() {
            let tarjetas = previsualizacionFotos.querySelectorAll("[data-tarjeta-foto]");
            let clavePrincipal = ordenFotosOrganizador[0];
            for (let tarjeta of tarjetas) {
                let mostrarPrincipal = false;
                if (tarjeta.dataset.claveFoto === clavePrincipal && marcadaParaEliminar(tarjeta) === false) {
                    mostrarPrincipal = true;
                }
                let indicadorPrincipal = tarjeta.querySelector("[data-foto-principal]");
                if (mostrarPrincipal) {
                    tarjeta.style.border = "2px solid var(--color-gris-claro)";
                    if (indicadorPrincipal !== null) {
                        indicadorPrincipal.classList.remove("d-none");
                    }
                } else {
                    tarjeta.style.border = "1px solid var(--color-gris)";
                    if (indicadorPrincipal !== null) {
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
                for (let tarjeta of tarjetas) {
                    clavesActuales.push(tarjeta.dataset.claveFoto);
                }

                let nuevoOrden = [];
                for (let clave of ordenFotosOrganizador) {
                    if (listaContiene(clavesActuales, clave)) {
                        nuevoOrden.push(clave);
                    }
                }
                ordenFotosOrganizador = nuevoOrden;

                for (let claveActual of clavesActuales) {
                    if (listaContiene(ordenFotosOrganizador, claveActual) === false) {
                        ordenFotosOrganizador.push(claveActual);
                    }
                }

                let tarjetasOrdenadas = [];
                for (let claveOrdenada of ordenFotosOrganizador) {
                    for (let tarjeta of tarjetas) {
                        if (tarjeta.dataset.claveFoto === claveOrdenada) {
                            tarjetasOrdenadas.push(tarjeta);
                        }
                    }
                }

                if (tarjetasOrdenadas.length === 0) {
                    fotoPrincipalOrganizador.textContent = "No hay fotografías";
                }

                let clavePrincipal = "";
                for (let tarjetaOrdenada of tarjetasOrdenadas) {
                    if (clavePrincipal === "" && marcadaParaEliminar(tarjetaOrdenada) === false) {
                        clavePrincipal = tarjetaOrdenada.dataset.claveFoto;
                    }
                }

                for (let tarjetaOriginal of tarjetasOrdenadas) {
                    let copia = tarjetaOriginal.cloneNode(true);
                    let indicadorPrincipal = copia.querySelector("[data-foto-principal]");
                    let eliminada = marcadaParaEliminar(tarjetaOriginal);
                    let esPrincipal = false;
                    if (clavePrincipal !== "" && tarjetaOriginal.dataset.claveFoto === clavePrincipal) {
                        esPrincipal = true;
                    }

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
                    if (tarjeta !== null && marcadaParaEliminar(tarjeta) === false) {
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
                    if (tarjetaDestino === null || marcadaParaEliminar(tarjetaDestino) === false) {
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

                        let origenValido = false;
                        if (indiceOrigen !== -1 && tarjetaArrastrada !== null && marcadaParaEliminar(tarjetaArrastrada) === false) {
                            origenValido = true;
                        }
                        let destinoValido = false;
                        if (tarjetaDestino === null || marcadaParaEliminar(tarjetaDestino) === false) {
                            destinoValido = true;
                        }

                        if (origenValido && destinoValido) {
                            evento.preventDefault();
                            let nuevaOrden = [];
                            for (let claveItem of ordenFotosOrganizador) {
                                if (claveItem !== claveArrastrada) {
                                    nuevaOrden.push(claveItem);
                                }
                            }

                            if (contenedor === fotoPrincipalOrganizador) {
                                nuevaOrden.unshift(claveArrastrada);
                            } else if (tarjetaDestino !== null) {
                                let claveDestino = tarjetaDestino.dataset.claveFoto;
                                let indiceDestino = nuevaOrden.indexOf(claveDestino);
                                let rectangulo = tarjetaDestino.getBoundingClientRect();
                                let colocarDespues = false;
                                if (evento.clientX > rectangulo.left + (rectangulo.width / 2)) {
                                    colocarDespues = true;
                                }
                                if (indiceDestino !== -1 && colocarDespues) {
                                    indiceDestino = indiceDestino + 1;
                                }
                                nuevaOrden.splice(indiceDestino, 0, claveArrastrada);
                            } else {
                                nuevaOrden.push(claveArrastrada);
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
                                if (listaContiene(imagenesMarcadasEliminar, imagenId) === false) {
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
                                if (listaContiene(archivosMarcadosEliminar, claveFoto) === false) {
                                    archivosMarcadosEliminar.push(claveFoto);
                                }
                            } else {
                                let indice = archivosMarcadosEliminar.indexOf(claveFoto);
                                if (indice !== -1) {
                                    archivosMarcadosEliminar.splice(indice, 1);
                                }
                            }
                        }

                        let nuevaPrincipal = "";
                        for (let clave of ordenFotosOrganizador) {
                            if (nuevaPrincipal === "") {
                                let tarjetaOrdenada = obtenerTarjetaOriginal(clave);
                                if (tarjetaOrdenada !== null && marcadaParaEliminar(tarjetaOrdenada) === false) {
                                    nuevaPrincipal = clave;
                                }
                            }
                        }

                        if (nuevaPrincipal !== "") {
                            let nuevoOrden = [];
                            for (let clave of ordenFotosOrganizador) {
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

        function formatoValido(archivo) {
            let formatosValidos = ["image/jpeg", "image/png", "image/webp"];
            let extensionesValidas = ["jpg", "jpeg", "png", "webp"];
            let partesNombre = archivo.name.split(".");
            let extension = partesNombre[partesNombre.length - 1].toLowerCase();
            let valido = false;
            if (listaContiene(formatosValidos, archivo.type) && listaContiene(extensionesValidas, extension)) {
                valido = true;
            }
            return valido;
        }

        function archivoDuplicado(archivo) {
            let duplicado = false;
            for (let archivoExistente of archivosSeleccionados) {
                if (archivo.name === archivoExistente.name && archivo.size === archivoExistente.size && archivo.lastModified === archivoExistente.lastModified) {
                    duplicado = true;
                }
            }
            return duplicado;
        }

        function obtenerTamanoTotal() {
            let tamanoTotal = 0;
            for (let archivoItem of archivosSeleccionados) {
                tamanoTotal = tamanoTotal + archivoItem.size;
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
            for (let tarjeta of tarjetas) {
                clavesActuales.push(tarjeta.dataset.claveFoto);
            }

            let nuevoOrden = [];
            for (let clave of ordenFotosOrganizador) {
                if (listaContiene(clavesActuales, clave)) {
                    nuevoOrden.push(clave);
                }
            }
            ordenFotosOrganizador = nuevoOrden;

            for (let claveActual of clavesActuales) {
                if (listaContiene(ordenFotosOrganizador, claveActual) === false) {
                    ordenFotosOrganizador.push(claveActual);
                }
            }

            let transferencia = new DataTransfer();
            let indicePrincipalReal = -1;

            for (let claveFoto of ordenFotosOrganizador) {
                let tarjeta = obtenerTarjetaOriginal(claveFoto);
                if (tarjeta !== null && tarjeta.dataset.tipoFoto === "nueva") {
                    if (listaContiene(archivosMarcadosEliminar, claveFoto) === false) {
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

            ignorarCambioInput = true;
            try {
                imagenesInput.files = transferencia.files;
            } catch (e) {
            }
            setTimeout(function () {
                ignorarCambioInput = false;
            }, 0);
            imagenPrincipalInput.value = indicePrincipalReal;
            actualizarOrdenImagenesInput();
            actualizarIndicadorPrincipalPrevisualizacion();
        }

        function actualizarPrevisualizacion() {
            for (let urlPrevia of urlsPrevisualizacion) {
                URL.revokeObjectURL(urlPrevia);
            }
            urlsPrevisualizacion = [];
            previsualizacionFotos.innerHTML = "";

            if (archivosSeleccionados.length === 0) {
                if (contenedorFotosNuevas !== null) {
                    contenedorFotosNuevas.classList.add("d-none");
                }
                actualizarArchivosInput();
            } else {
                if (contenedorFotosNuevas !== null) {
                    contenedorFotosNuevas.classList.remove("d-none");
                }
                let indiceActual = 0;
                for (let archivo of archivosSeleccionados) {
                    let claveFoto = "nueva-" + archivo.name + "-" + archivo.size + "-" + archivo.lastModified;
                    let eliminada = listaContiene(archivosMarcadosEliminar, claveFoto);
                    let urlImagen = URL.createObjectURL(archivo);
                    urlsPrevisualizacion.push(urlImagen);

                    let tarjeta = plantillaTarjetaFoto.content.firstElementChild.cloneNode(true);
                    tarjeta.dataset.tipoFoto = "nueva";
                    tarjeta.dataset.claveFoto = claveFoto;
                    tarjeta.dataset.indiceArchivo = indiceActual;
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
                    indiceActual = indiceActual + 1;
                }
                actualizarArchivosInput();
            }
        }

        function copiarFileAMemoria(archivo) {
            let promesa = archivo.arrayBuffer().then(function (contenido) {
                let copiaArchivo = new File([contenido], archivo.name, {
                    type: archivo.type,
                    lastModified: archivo.lastModified
                });
                return copiaArchivo;
            }).catch(function () {
                return null;
            });
            return promesa;
        }

        function tamanoDeLista(lista) {
            let total = 0;
            for (let item of lista) {
                total = total + item.size;
            }
            return total;
        }

        function mismoArchivo(a, b) {
            let sonIguales = false;
            if (a.name === b.name && a.size === b.size && a.lastModified === b.lastModified) {
                sonIguales = true;
            }
            return sonIguales;
        }

        function incorporarArchivos(nuevosArchivos) {
            let archivosInvalidos = 0;
            let archivosDuplicados = 0;
            let archivosDemasiadoGrandes = 0;
            let archivosQueSuperanTotal = 0;
            let aceptados = [];

            ocultarAviso();

            for (let archivo of nuevosArchivos) {
                let repetidoEnLote = false;
                for (let aceptado of aceptados) {
                    if (mismoArchivo(archivo, aceptado)) {
                        repetidoEnLote = true;
                    }
                }
                if (formatoValido(archivo) === false) {
                    archivosInvalidos = archivosInvalidos + 1;
                } else if (archivo.size > TAMANO_MAXIMO_IMAGEN) {
                    archivosDemasiadoGrandes = archivosDemasiadoGrandes + 1;
                } else if (archivoDuplicado(archivo) || repetidoEnLote) {
                    archivosDuplicados = archivosDuplicados + 1;
                } else if (obtenerTamanoTotal() + tamanoDeLista(aceptados) + archivo.size > TAMANO_MAXIMO_TOTAL) {
                    archivosQueSuperanTotal = archivosQueSuperanTotal + 1;
                } else {
                    aceptados.push(archivo);
                }
            }

            let copias = [];
            for (let aceptado of aceptados) {
                copias.push(copiarFileAMemoria(aceptado));
            }

            Promise.all(copias).then(function (archivosEnMemoria) {
                let archivosIlegibles = 0;
                for (let archivoMemoria of archivosEnMemoria) {
                    if (archivoMemoria === null) {
                        archivosIlegibles = archivosIlegibles + 1;
                    } else {
                        archivosSeleccionados.push(archivoMemoria);
                    }
                }

                actualizarPrevisualizacion();

                if (archivosSeleccionados.length > 0) {
                    guardarBorradorFotosEnBd(claveBorradorFormulario, archivosSeleccionados);
                }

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
                if (archivosIlegibles > 0) {
                    mensajes.push(archivosIlegibles + " archivo(s) no añadido porque no se pudo leer (puede haberse movido o eliminado)");
                }
                mostrarAviso(mensajes);
            });
        }

        function convertirListaArchivos(lista) {
            let arreglo = [];
            if (lista) {
                for (let item of lista) {
                    arreglo.push(item);
                }
            }
            return arreglo;
        }

        imagenesInput.addEventListener("change", function () {
            if (ignorarCambioInput === false) {
                incorporarArchivos(convertirListaArchivos(imagenesInput.files));
            }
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
            let archivosSoltados = [];
            if (evento.dataTransfer && evento.dataTransfer.files) {
                archivosSoltados = convertirListaArchivos(evento.dataTransfer.files);
            }
            incorporarArchivos(archivosSoltados);
        });

        if (formulario) {
            let enlacesCancelar = formulario.querySelectorAll("a[href]");
            for (let enlace of enlacesCancelar) {
                if (enlace.textContent && enlace.textContent.trim().toLowerCase() === "cancelar") {
                    enlace.addEventListener("click", function () {
                        borrarBorradorFotosEnBd(claveBorradorFormulario);
                    });
                }
            }

            let botonesGuardar = document.querySelectorAll("[data-guardar-animal]");
            for (let botonGuardar of botonesGuardar) {
                botonGuardar.addEventListener("click", function () {
                    if (archivosSeleccionados.length > 0) {
                        guardarBorradorFotosEnBd(claveBorradorFormulario, archivosSeleccionados);
                    }
                }, true);
            }

            formulario.addEventListener("submit", function (evento) {
                let tamanoTotal = obtenerTamanoTotal();
                let existeImagenDemasiadoGrande = false;
                for (let archivoItem of archivosSeleccionados) {
                    if (archivoItem.size > TAMANO_MAXIMO_IMAGEN) {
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
                } else {
                    marcarEnvio();
                    guardarEstadoSesion();
                    if (archivosSeleccionados.length > 0) {
                        guardarBorradorFotosEnBd(claveBorradorFormulario, archivosSeleccionados);
                    } else {
                        borrarBorradorFotosEnBd(claveBorradorFormulario);
                    }
                }
            });
        }

        function inicializarEstadoFotos() {
            limpiarEstadoFotosNuevas();

            let hayErrores = formularioTieneErroresServidor();
            let envioReciente = hayEnvioReciente();
            let mismoFormulario = vieneDelMismoFormulario();
            let restaurar = false;
            if (hayErrores && envioReciente && mismoFormulario) {
                restaurar = true;
            }
            console.info("[fotos] restaurar borrador:", restaurar,
                {
                    hayErrores: hayErrores,
                    envioReciente: envioReciente,
                    mismoFormulario: mismoFormulario,
                    referrer: document.referrer
                });

            if (restaurar) {
                borrarMarcaEnvio();
                let estadoGuardado = leerEstadoSesion();
                borrarEstadoSesion();
                leerBorradorFotosEnBd(claveBorradorFormulario).then(function (archivosGuardados) {
                    if (archivosGuardados.length > 0) {
                        archivosSeleccionados = archivosGuardados;
                    }
                    aplicarEstadoGuardado(estadoGuardado);
                    actualizarPrevisualizacion();
                });
            } else {
                borrarMarcaEnvio();
                borrarEstadoSesion();
                borrarBorradorFotosEnBd(claveBorradorFormulario);
            }
        }

        inicializarEstadoFotos();

        window.addEventListener("pageshow", function () {
            if (formularioTieneErroresServidor() === false) {
                limpiarEstadoFotosNuevas();
                borrarMarcaEnvio();
                borrarEstadoSesion();
            }
        });
    }
});