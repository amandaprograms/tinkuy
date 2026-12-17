document.addEventListener("DOMContentLoaded", function () {
    function marcarFilasBajaEnTabla() {
        let filas = document.querySelectorAll("#tablaPersonasAdmin tbody tr");
        for (let fila of filas) {
            if (fila.classList.contains("fila-suave") || fila.dataset.baja === "true") {
                fila.classList.add("fila-suave");
            } else {
                fila.classList.remove("fila-suave");
            }
        }
    }

    requestAnimationFrame(function () {
        let tabla = initCustomDataTable("#tablaPersonasAdmin", {
            searchable: true,
            perPage: 5,
            columns: [{select: [0, 9], sortable: false}],
            buscadorExterno: "#buscadorExterno"
        });

        marcarFilasBajaEnTabla();

        if (tabla) {
            tabla.on("datatable.init", function () {
                document.documentElement.classList.add("tabla-personas-lista");
                marcarFilasBajaEnTabla();
                document.dispatchEvent(new Event("tablaPersonasInicializada"));
            });

            tabla.on("datatable.page", function () {
                marcarFilasBajaEnTabla();
            });

            tabla.on("datatable.sort", function () {
                marcarFilasBajaEnTabla();
            });

            tabla.on("datatable.search", function () {
                marcarFilasBajaEnTabla();
            });
        } else {
            document.dispatchEvent(new Event("tablaPersonasInicializada"));
        }
    });

    let modalEliminar = document.querySelector("#modalEliminar");
    if (modalEliminar) {
        modalEliminar.addEventListener("show.bs.modal", function (event) {
            let boton = event.relatedTarget;
            if (boton) {
                modalEliminar.querySelector("#modalEliminarNombre").textContent = boton.dataset.nombre;
                modalEliminar.querySelector("#formEliminar").action = boton.dataset.url;
            }
        });
    }
});