document.addEventListener("DOMContentLoaded", function () {

    requestAnimationFrame(function () {

        let tabla = initCustomDataTable("#tablaAnimalesAdmin", {
            searchable: true,
            perPage: 5,
            columns: [{select: [0, 5, 11], sortable: false}],
            buscadorExterno: "#buscadorExterno"
        });

        if (tabla) {
            tabla.on("datatable.init", function () {
                document.documentElement.classList.add("tabla-animales-lista");
            });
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