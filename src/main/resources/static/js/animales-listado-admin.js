function marcarFilasFallecidosEnTabla() {
    let filas = document.querySelectorAll("#tablaAnimalesAdmin tbody tr");
    let i = 0;

    while (i < filas.length) {
        let fila = filas[i];

        if (fila.classList.contains("fila-suave") || fila.dataset.fallecido === "true") {
            fila.classList.add("fila-suave");
        } else {
            fila.classList.remove("fila-suave");
        }

        i = i + 1;
    }
}

document.addEventListener("DOMContentLoaded", function () {

    requestAnimationFrame(function () {

        let tabla = initCustomDataTable("#tablaAnimalesAdmin", {
            searchable: true,
            perPage: 5,
            columns: [{select: [0, 5, 11], sortable: false}],
            buscadorExterno: "#buscadorExterno"
        });

        marcarFilasFallecidosEnTabla();

        if (tabla) {
            tabla.on("datatable.init", function () {
                document.documentElement.classList.add("tabla-animales-lista");
                marcarFilasFallecidosEnTabla();
                document.dispatchEvent(new Event("tablaAnimalesInicializada"));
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
            document.dispatchEvent(new Event("tablaAnimalesInicializada"));
        }

    });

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