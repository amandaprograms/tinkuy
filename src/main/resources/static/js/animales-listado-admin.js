document.addEventListener("DOMContentLoaded", function () {
    function marcarFilasFallecidosEnTabla() {
        let filas = document.querySelectorAll("#tablaAnimalesAdmin tbody tr");
        for (let fila of filas) {
            let esFallecido = false;
            if (fila.classList.contains("fila-suave") || fila.dataset.fallecido === "true") {
                esFallecido = true;
            }
            if (esFallecido) {
                fila.classList.add("fila-suave");
            } else {
                fila.classList.remove("fila-suave");
            }
        }
    }

    requestAnimationFrame(function () {
        let opcionesTabla = {
            searchable: true,
            perPage: 5,
            columns: [{select: [0, 5, 11], sortable: false}],
            buscadorExterno: "#buscadorExterno"
        };
        let tabla = initCustomDataTable("#tablaAnimalesAdmin", opcionesTabla);

        marcarFilasFallecidosEnTabla();

        if (tabla) {
            tabla.on("datatable.init", function () {
                document.documentElement.classList.add("tabla-animales-lista");
                marcarFilasFallecidosEnTabla();
                let eventoInicializada = new Event("tablaAnimalesInicializada");
                document.dispatchEvent(eventoInicializada);
            });

            tabla.on("datatable.page", function () {
                marcarFilasFallecidosEnTabla();
            });

            tabla.on("datatable.sort", function () {
                marcarFilasFallecidosEnTabla();
            });

            tabla.on("datatable.search", function () {
                marcarFilasFallecidosEnTabla();
            });
        } else {
            let eventoFallback = new Event("tablaAnimalesInicializada");
            document.dispatchEvent(eventoFallback);
        }
    });

    let modalEliminar = document.querySelector("#modalEliminar");
    if (modalEliminar) {
        modalEliminar.addEventListener("show.bs.modal", function (event) {
            let boton = event.relatedTarget;
            if (boton) {
                let elementoNombre = modalEliminar.querySelector("#modalEliminarNombre");
                if (elementoNombre) {
                    elementoNombre.textContent = boton.dataset.nombre;
                }
                let formularioEliminar = modalEliminar.querySelector("#formEliminar");
                if (formularioEliminar) {
                    formularioEliminar.action = boton.dataset.url;
                }
            }
        });
    }
});