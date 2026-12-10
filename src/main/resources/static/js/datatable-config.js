window.initCustomDataTable = function (selectorId, customOptions) {
    let instanciaFinal = null;
    let opcionesUsuario = {};

    if (customOptions) {
        opcionesUsuario = customOptions;
    }

    let targetElement = document.querySelector(selectorId);

    if (targetElement) {
        let ConstructorInstance = null;

        if (typeof simpleDatatables !== "undefined" && simpleDatatables.DataTable) {
            ConstructorInstance = simpleDatatables.DataTable;
        } else if (typeof simpleDatatables !== "undefined") {
            ConstructorInstance = simpleDatatables;
        } else if (typeof window.simpleDatatables !== "undefined") {
            ConstructorInstance = window.simpleDatatables;
        }

        if (!ConstructorInstance) {
            console.error("Simple-DataTables no está cargado en el sistema.");
        } else {
            targetElement.classList.add("desvanecer-datatable");

            let defaultOptions = {
                searchable: true,
                fixedHeight: false,
                fixedColumns: false,
                scrollY: "",
                perPage: 10,
                paging: true,
                firstLast: true,
                nextPrev: true,
                firstText: "Primero",
                lastText: "Último",
                prevText: "‹",
                nextText: "›",
                classes: {
                    wrapper: "datatable-wrapper property-table",
                    container: "datatable-container table-responsive mt-2 mb-0",
                    top: "datatable-top d-flex justify-content-start mb-3",
                    bottom: "datatable-bottom row align-items-center mt-0 gy-3",
                    search: "datatable-search position-relative",
                    input: "form-control py-2 ps-5",
                    dropdown: "datatable-dropdown",
                    selector: "form-select form-select-sm w-auto mx-1",
                    pagination: "datatable-pagination pagination pagination-sm mb-0",
                    info: "datatable-info text-muted small"
                },
                labels: {
                    placeholder: "Buscar...",
                    searchTitle: "Buscar...",
                    perPage: "registros por página",
                    noRows: "No se encontraron resultados",
                    noResults: "No se han encontrado resultados para la búsqueda",
                    info: "Mostrando {start} a {end} de {rows} registros",
                    first: "Primero",
                    last: "Último",
                    next: "›",
                    previous: "‹"
                },
                template: function (options) {
                    return `
                        <div class='${options.classes.top}' style="display: none !important;">
                            <div class='${options.classes.search}'>
                                <input class='${options.classes.input}' type='search'>
                            </div>
                        </div>

                        <div class='${options.classes.container}'></div>

                        <div class='${options.classes.bottom}'>
                            <div class='col-12 col-md-6 col-xl-4 order-2 order-md-1 d-flex justify-content-center justify-content-md-start'>
                                <div class='${options.classes.dropdown}'>
                                    <label class="d-flex align-items-center mb-0 custom-dt-text">
                                        <select class='${options.classes.selector}'></select> ${options.labels.perPage}
                                    </label>
                                </div>
                            </div>
                            <div class='col-12 col-md-6 col-xl-4 order-3 order-md-2 order-xl-3 text-center text-md-end'>
                                <div class='${options.classes.info} custom-dt-text'></div>
                            </div>
                            <div class='col-12 col-xl-4 order-1 order-md-3 order-xl-2 d-flex justify-content-center'>
                                <nav class='${options.classes.pagination}'></nav>
                            </div>
                        </div>
                    `;
                }
            };

            let finalOptions = Object.assign({}, defaultOptions, opcionesUsuario);

            if (opcionesUsuario.classes) {
                finalOptions.classes = Object.assign({}, defaultOptions.classes, opcionesUsuario.classes);
            }

            if (opcionesUsuario.labels) {
                finalOptions.labels = Object.assign({}, defaultOptions.labels, opcionesUsuario.labels);
            }

            let contenedorTabla = targetElement.closest("#tablaAdmin");
            let indicadorCarga = null;

            if (contenedorTabla) {
                indicadorCarga = contenedorTabla.querySelector(".indicador-carga-tabla");
            } else {
                indicadorCarga = document.querySelector("#tablaAdmin .indicador-carga-tabla");
            }

            if (indicadorCarga) {
                indicadorCarga.style.display = "flex";
            }

            let datatableInstance = new ConstructorInstance(targetElement, finalOptions);

            function obtenerEstadoPaginacionDom(wrapper) {
                let resultado = {
                    paginaActual: 1,
                    totalPaginas: 1,
                    encontrado: false
                };

                if (wrapper) {
                    let controles = wrapper.querySelectorAll(
                        ".datatable-pagination a, .datatable-pagination button"
                    );
                    let mayorPagina = 1;
                    let paginaActiva = 1;

                    let i = 0;
                    while (i < controles.length) {
                        let control = controles[i];
                        let texto = control.textContent.trim();
                        let numeroPagina = parseInt(texto, 10);

                        if (!isNaN(numeroPagina) && numeroPagina > 0) {
                            resultado.encontrado = true;

                            if (numeroPagina > mayorPagina) {
                                mayorPagina = numeroPagina;
                            }

                            let itemPadre = control.closest("li");
                            let esActivo = false;

                            if (control.classList.contains("datatable-active")) {
                                esActivo = true;
                            }

                            if (control.classList.contains("active")) {
                                esActivo = true;
                            }

                            if (itemPadre) {
                                if (itemPadre.classList.contains("datatable-active")) {
                                    esActivo = true;
                                }

                                if (itemPadre.classList.contains("active")) {
                                    esActivo = true;
                                }
                            }

                            if (esActivo) {
                                paginaActiva = numeroPagina;
                            }
                        }

                        i = i + 1;
                    }

                    resultado.paginaActual = paginaActiva;
                    resultado.totalPaginas = mayorPagina;
                }

                return resultado;
            }

            function aplicarEstadoControl(control, deshabilitado) {
                if (control) {
                    let itemPadre = control.closest("li");
                    let destino = control;

                    if (itemPadre) {
                        destino = itemPadre;
                    }

                    if (deshabilitado) {
                        destino.classList.add("disabled");
                        destino.classList.add("datatable-disabled");
                        control.setAttribute("aria-disabled", "true");

                        if (control.tagName === "BUTTON") {
                            control.disabled = true;
                        }
                    } else {
                        destino.classList.remove("disabled");
                        destino.classList.remove("datatable-disabled");
                        control.removeAttribute("aria-disabled");

                        if (control.tagName === "BUTTON") {
                            control.disabled = false;
                        }
                    }
                }
            }

            function sincronizarBotonesExtremos(instancia) {
                let wrapper = targetElement.closest(".datatable-wrapper");

                if (wrapper) {
                    let controles = wrapper.querySelectorAll(
                        ".datatable-pagination a, .datatable-pagination button"
                    );
                    let estadoDom = obtenerEstadoPaginacionDom(wrapper);
                    let paginaActual = estadoDom.paginaActual;
                    let totalPaginas = estadoDom.totalPaginas;

                    if (!estadoDom.encontrado) {
                        if (instancia && typeof instancia.currentPage === "number") {
                            paginaActual = instancia.currentPage;
                        }

                        if (instancia && instancia.totalPages) {
                            totalPaginas = instancia.totalPages;
                        }
                    }

                    let enPrimeraPagina = false;
                    let enUltimaPagina = false;

                    if (paginaActual <= 1) {
                        enPrimeraPagina = true;
                    }

                    if (paginaActual >= totalPaginas) {
                        enUltimaPagina = true;
                    }

                    let textoPrimero = finalOptions.firstText;
                    let textoUltimo = finalOptions.lastText;

                    let i = 0;
                    while (i < controles.length) {
                        let control = controles[i];
                        let texto = control.textContent.trim();

                        if (texto === textoPrimero) {
                            aplicarEstadoControl(control, enPrimeraPagina);
                        }

                        if (texto === textoUltimo) {
                            aplicarEstadoControl(control, enUltimaPagina);
                        }

                        i = i + 1;
                    }
                }
            }

            let estadoCarga = {
                inicializada: 0
            };

            function alInicializarTabla() {
                if (estadoCarga.inicializada === 0) {
                    estadoCarga.inicializada = 1;
                    targetElement.classList.add("datatable-init");
                    sincronizarBotonesExtremos(datatableInstance);

                    let contenedorCargando = null;

                    if (contenedorTabla) {
                        contenedorCargando = contenedorTabla.querySelector(".cargando-tabla");
                    } else {
                        contenedorCargando = document.querySelector("#tablaAdmin .cargando-tabla");
                    }

                    if (contenedorCargando) {
                        contenedorCargando.classList.remove("cargando-tabla");
                    }

                    if (indicadorCarga) {
                        indicadorCarga.style.display = "none";
                    }

                    let detalleEvento = {
                        selector: selectorId,
                        elemento: targetElement,
                        instancia: datatableInstance
                    };

                    document.dispatchEvent(new CustomEvent("tablaAdminInicializada", {
                        detail: detalleEvento
                    }));
                    document.dispatchEvent(new CustomEvent("tablaAnimalesInicializada", {
                        detail: detalleEvento
                    }));
                }
            }

            window.ultimaTablaAdmin = datatableInstance;
            window.instanciaTablaAnimalesAdmin = datatableInstance;

            datatableInstance.on("datatable.init", alInicializarTabla);

            setTimeout(alInicializarTabla, 0);

            datatableInstance.on("datatable.page", function () {
                setTimeout(function () {
                    sincronizarBotonesExtremos(datatableInstance);
                }, 0);
            });

            datatableInstance.on("datatable.sort", function () {
                setTimeout(function () {
                    sincronizarBotonesExtremos(datatableInstance);
                }, 0);
            });

            datatableInstance.on("datatable.perpage", function () {
                setTimeout(function () {
                    sincronizarBotonesExtremos(datatableInstance);
                }, 0);
            });

            if (opcionesUsuario.buscadorExterno) {
                let inputExterno = document.querySelector(opcionesUsuario.buscadorExterno);
                if (inputExterno) {
                    let temporizadorVacio = null;

                    inputExterno.addEventListener("input", function (e) {
                        datatableInstance.search(e.target.value);
                        sincronizarBotonesExtremos(datatableInstance);

                        if (temporizadorVacio !== null) {
                            clearTimeout(temporizadorVacio);
                        }

                        temporizadorVacio = setTimeout(function () {
                            let wrapper = targetElement.closest(".datatable-wrapper");
                            if (wrapper) {
                                let infoDiv = wrapper.querySelector(".datatable-empty");
                                if (infoDiv) {
                                    infoDiv.textContent = finalOptions.labels.noRows;
                                }
                            }
                            sincronizarBotonesExtremos(datatableInstance);
                        }, 50);
                    });
                }
            }

            instanciaFinal = datatableInstance;
        }
    }

    return instanciaFinal;
};