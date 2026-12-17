document.addEventListener("DOMContentLoaded", function () {
    function leerMedidasMiniaturas() {
        let rootStyles = window.getComputedStyle(document.documentElement);
        let ancho = parseFloat(rootStyles.getPropertyValue("--miniatura-ancho"));
        if (Number.isNaN(ancho)) {
            ancho = 112;
        }
        let alto = parseFloat(rootStyles.getPropertyValue("--miniatura-alto"));
        if (Number.isNaN(alto)) {
            alto = 56;
        }
        let minMas = parseFloat(rootStyles.getPropertyValue("--miniatura-mas-min-ancho"));
        if (Number.isNaN(minMas)) {
            minMas = 64;
        }
        let medidas = {
            ancho: ancho,
            alto: alto,
            minMas: minMas
        };
        return medidas;
    }

    function leerDatosImagenes() {
        let elementos = document.querySelectorAll("#imagenesGaleriaUser [data-src]");
        let lista = [];
        let indicePosicion = 0;

        for (let el of elementos) {
            let src = el.getAttribute("data-src");
            if (!src) {
                src = "";
            }
            let alt = el.getAttribute("data-alt");
            if (!alt) {
                alt = "";
            }
            let attrIndice = el.getAttribute("data-indice");
            let indice = indicePosicion;
            if (attrIndice !== null && attrIndice !== "") {
                let convertido = Number(attrIndice);
                if (Number.isNaN(convertido) === false) {
                    indice = convertido;
                }
            }
            lista.push({
                src: src,
                alt: alt,
                indice: indice
            });
            indicePosicion = indicePosicion + 1;
        }

        return lista;
    }

    let fotoPrincipal = document.getElementById("fotoPrincipal");
    let contenedorFotoPrincipal = null;
    if (fotoPrincipal) {
        contenedorFotoPrincipal = fotoPrincipal.closest(".foto-principal-user");
    }
    let contenedorMiniaturasUser = document.querySelector(".miniaturas-user");
    let botonAbrirGaleria = document.getElementById("abrirGaleriaUser");

    let datosImagenes = leerDatosImagenes();

    let modalGaleria = document.getElementById("modalGaleriaUser");
    let imagenGaleria = document.getElementById("imagenGaleriaUser");
    let pieGaleria = document.getElementById("pieGaleriaUser");
    let contadorGaleria = document.getElementById("contadorGaleriaUser");
    let cerrarGaleria = document.getElementById("cerrarGaleriaUser");
    let anteriorGaleria = document.getElementById("anteriorGaleriaUser");
    let siguienteGaleria = document.getElementById("siguienteGaleriaUser");

    let indiceActual = 0;
    let miniaturas = [];

    function crearMiniaturaElemento(item, pos) {
        let btn = document.createElement("button");
        btn.type = "button";
        btn.className = "miniatura-btn miniatura-user p-0 overflow-hidden rounded-3";
        btn.setAttribute("aria-label", "Ver fotografía " + (pos + 1));
        btn.setAttribute("data-indice", String(item.indice));

        let altTexto = "";
        if (item.alt) {
            altTexto = item.alt;
        }
        let srcTexto = "";
        if (item.src) {
            srcTexto = item.src;
        }

        btn.setAttribute("data-alt", altTexto);
        btn.setAttribute("data-src", srcTexto);

        let img = document.createElement("img");
        img.className = "w-100 h-100 object-fit-cover d-block";
        img.src = srcTexto;
        if (altTexto) {
            img.alt = altTexto;
        } else {
            img.alt = "Fotografía " + (pos + 1);
        }
        btn.appendChild(img);

        btn.addEventListener("click", function (event) {
            event.stopPropagation();
            let idxAttr = Number(btn.getAttribute("data-indice"));
            if (Number.isNaN(idxAttr)) {
                seleccionarFotoPrincipal(pos);
            } else {
                seleccionarFotoPrincipal(idxAttr);
            }
        });

        return btn;
    }

    function asegurarBotonMas() {
        let resultado = null;
        if (contenedorMiniaturasUser) {
            if (!botonAbrirGaleria) {
                botonAbrirGaleria = document.createElement("button");
                botonAbrirGaleria.type = "button";
                botonAbrirGaleria.id = "abrirGaleriaUser";
                botonAbrirGaleria.className = "miniaturas-mas-user rounded-3 d-flex flex-column align-items-center justify-content-center";
                botonAbrirGaleria.setAttribute("aria-label", "Abrir galería completa");

                let span = document.createElement("span");
                span.textContent = "+1";
                let small = document.createElement("small");
                small.textContent = "Ver todas";

                botonAbrirGaleria.appendChild(span);
                botonAbrirGaleria.appendChild(small);
            }

            if (!botonAbrirGaleria.dataset.listenerGaleria) {
                botonAbrirGaleria.addEventListener("click", function (event) {
                    event.preventDefault();
                    event.stopPropagation();
                    datosImagenes = leerDatosImagenes();
                    abrirGaleria(indiceActual);
                });
                botonAbrirGaleria.dataset.listenerGaleria = "true";
            }

            resultado = botonAbrirGaleria;
        }
        return resultado;
    }

    function actualizarMiniaturaActiva(indice) {
        for (let miniatura of miniaturas) {
            let idxMini = Number(miniatura.getAttribute("data-indice"));
            if (idxMini === indice) {
                miniatura.classList.add("miniatura-activa");
                miniatura.classList.add("activa");
            } else {
                miniatura.classList.remove("miniatura-activa");
                miniatura.classList.remove("activa");
            }
        }
    }

    function seleccionarFotoPrincipal(indice) {
        datosImagenes = leerDatosImagenes();
        if (datosImagenes.length > 0) {
            let total = datosImagenes.length;
            indiceActual = ((indice % total) + total) % total;
            let item = datosImagenes[indiceActual];

            if (fotoPrincipal && item && item.src) {
                fotoPrincipal.src = item.src;
                if (item.alt) {
                    fotoPrincipal.alt = item.alt;
                } else {
                    fotoPrincipal.alt = "";
                }
            }
            actualizarMiniaturaActiva(indiceActual);
        }
    }

    function renderizarFilaAdaptativa() {
        datosImagenes = leerDatosImagenes();

        if (contenedorMiniaturasUser) {
            let totalFotos = datosImagenes.length;
            if (totalFotos <= 1) {
                contenedorMiniaturasUser.innerHTML = "";
                miniaturas = [];
            } else {
                let estilos = window.getComputedStyle(contenedorMiniaturasUser);
                let gap = parseFloat(estilos.columnGap);
                if (Number.isNaN(gap)) {
                    gap = parseFloat(estilos.gap);
                }
                if (Number.isNaN(gap)) {
                    gap = 10;
                }

                let paddingIzq = parseFloat(estilos.paddingLeft);
                if (Number.isNaN(paddingIzq)) {
                    paddingIzq = 0;
                }
                let paddingDer = parseFloat(estilos.paddingRight);
                if (Number.isNaN(paddingDer)) {
                    paddingDer = 0;
                }
                let paddingLateral = paddingIzq + paddingDer;
                let anchoContenedor = contenedorMiniaturasUser.clientWidth;

                if (anchoContenedor > 0) {
                    let medidas = leerMedidasMiniaturas();
                    let anchoUtil = Math.max(0, anchoContenedor - paddingLateral);
                    let paso = medidas.ancho + gap;

                    let maxSinBoton = Math.max(1, Math.floor((anchoUtil + gap) / paso));
                    let visibles = Math.min(totalFotos, maxSinBoton);

                    if (visibles < totalFotos) {
                        let estadoAjuste = 1;
                        while (visibles > 0 && estadoAjuste === 1) {
                            let anchoMiniaturas = (visibles * medidas.ancho) + (Math.max(0, visibles - 1) * gap);
                            let huecoRestante = anchoUtil - anchoMiniaturas - gap;
                            if (huecoRestante >= medidas.minMas) {
                                estadoAjuste = 0;
                            } else {
                                visibles = visibles - 1;
                            }
                        }
                        if (visibles <= 0) {
                            visibles = 1;
                        }
                    }

                    contenedorMiniaturasUser.innerHTML = "";
                    miniaturas = [];

                    let indiceVisible = 0;
                    for (let itemImagen of datosImagenes) {
                        if (indiceVisible < visibles) {
                            let miniaturaEl = crearMiniaturaElemento(itemImagen, indiceVisible);
                            miniaturaEl.style.flex = "0 0 " + medidas.ancho + "px";
                            miniaturaEl.style.width = medidas.ancho + "px";
                            miniaturaEl.style.minWidth = medidas.ancho + "px";
                            miniaturaEl.style.maxWidth = medidas.ancho + "px";
                            miniaturaEl.style.height = medidas.alto + "px";
                            contenedorMiniaturasUser.appendChild(miniaturaEl);
                            miniaturas.push(miniaturaEl);
                            indiceVisible = indiceVisible + 1;
                        }
                    }

                    let restantes = totalFotos - visibles;
                    if (restantes > 0) {
                        let btnMas = asegurarBotonMas();
                        if (btnMas) {
                            let spanMas = btnMas.querySelector("span");
                            if (spanMas) {
                                spanMas.textContent = "+" + restantes;
                            }
                            btnMas.style.display = "flex";
                            btnMas.style.flex = "1 1 auto";
                            btnMas.style.width = "auto";
                            btnMas.style.minWidth = medidas.minMas + "px";
                            btnMas.style.height = medidas.alto + "px";
                            contenedorMiniaturasUser.appendChild(btnMas);
                        }
                    } else if (botonAbrirGaleria && botonAbrirGaleria.parentNode === contenedorMiniaturasUser) {
                        contenedorMiniaturasUser.removeChild(botonAbrirGaleria);
                    }

                    actualizarMiniaturaActiva(indiceActual);
                }
            }
        } else {
            miniaturas = [];
        }
    }

    function renderizarVisor() {
        datosImagenes = leerDatosImagenes();
        if (datosImagenes.length > 0 && modalGaleria) {
            let total = datosImagenes.length;
            if (indiceActual >= total) {
                indiceActual = total - 1;
            }
            let item = datosImagenes[indiceActual];
            if (!item) {
                item = datosImagenes[0];
            }

            if (imagenGaleria) {
                imagenGaleria.src = item.src;
                if (item.alt) {
                    imagenGaleria.alt = item.alt;
                } else {
                    imagenGaleria.alt = "";
                }
            }
            if (pieGaleria) {
                if (item.alt) {
                    pieGaleria.textContent = item.alt;
                    pieGaleria.style.display = "";
                } else {
                    pieGaleria.textContent = "";
                    pieGaleria.style.display = "none";
                }
            }
            if (contadorGaleria) {
                contadorGaleria.textContent = (indiceActual + 1) + " / " + total;
            }
            if (anteriorGaleria) {
                if (indiceActual <= 0) {
                    anteriorGaleria.setAttribute("disabled", "");
                    anteriorGaleria.style.display = "none";
                } else {
                    anteriorGaleria.removeAttribute("disabled");
                    anteriorGaleria.style.display = "";
                }
            }
            if (siguienteGaleria) {
                if (indiceActual >= total - 1) {
                    siguienteGaleria.setAttribute("disabled", "");
                    siguienteGaleria.style.display = "none";
                } else {
                    siguienteGaleria.removeAttribute("disabled");
                    siguienteGaleria.style.display = "";
                }
            }
        }
    }

    function abrirGaleria(indice) {
        datosImagenes = leerDatosImagenes();
        if (datosImagenes.length > 0 && modalGaleria) {
            let total = datosImagenes.length;
            let idx = indiceActual;
            if (typeof indice === "number") {
                idx = indice;
            }
            indiceActual = ((idx % total) + total) % total;
            renderizarVisor();
            modalGaleria.classList.add("visible");
            modalGaleria.setAttribute("aria-hidden", "false");
            document.body.classList.add("galeria-abierta");
            if (cerrarGaleria) {
                cerrarGaleria.focus();
            }
        }
    }

    function cerrarVisor() {
        if (modalGaleria) {
            modalGaleria.classList.remove("visible");
            modalGaleria.setAttribute("aria-hidden", "true");
            document.body.classList.remove("galeria-abierta");
        }
    }

    if (contenedorFotoPrincipal) {
        contenedorFotoPrincipal.addEventListener("click", function () {
            abrirGaleria(indiceActual);
        });
    } else if (fotoPrincipal) {
        fotoPrincipal.addEventListener("click", function () {
            abrirGaleria(indiceActual);
        });
    }

    if (cerrarGaleria) {
        cerrarGaleria.addEventListener("click", cerrarVisor);
    }

    if (anteriorGaleria) {
        anteriorGaleria.addEventListener("click", function () {
            if (indiceActual > 0) {
                indiceActual = indiceActual - 1;
                renderizarVisor();
                seleccionarFotoPrincipal(indiceActual);
            }
        });
    }

    if (siguienteGaleria) {
        siguienteGaleria.addEventListener("click", function () {
            datosImagenes = leerDatosImagenes();
            if (indiceActual < datosImagenes.length - 1) {
                indiceActual = indiceActual + 1;
                renderizarVisor();
                seleccionarFotoPrincipal(indiceActual);
            }
        });
    }

    if (modalGaleria) {
        modalGaleria.addEventListener("click", function (event) {
            if (event.target === modalGaleria) {
                cerrarVisor();
            }
        });
    }

    document.addEventListener("keydown", function (event) {
        if (modalGaleria && modalGaleria.classList.contains("visible")) {
            datosImagenes = leerDatosImagenes();
            if (event.key === "Escape") {
                cerrarVisor();
            } else if (event.key === "ArrowLeft" && indiceActual > 0) {
                indiceActual = indiceActual - 1;
                renderizarVisor();
                seleccionarFotoPrincipal(indiceActual);
            } else if (event.key === "ArrowRight" && indiceActual < datosImagenes.length - 1) {
                indiceActual = indiceActual + 1;
                renderizarVisor();
                seleccionarFotoPrincipal(indiceActual);
            }
        }
    });

    renderizarFilaAdaptativa();
    window.addEventListener("load", renderizarFilaAdaptativa);
    window.addEventListener("resize", renderizarFilaAdaptativa);

    if (contenedorMiniaturasUser && typeof ResizeObserver !== "undefined") {
        let observador = new ResizeObserver(function () {
            renderizarFilaAdaptativa();
        });
        observador.observe(contenedorMiniaturasUser);
    }
});