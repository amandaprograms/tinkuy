document.addEventListener("DOMContentLoaded", function () {
    let miTabla = initCustomDataTable("#tablaAnimalesAdmin", {
        searchable: true,
        perPage: 5,
        columns: [{select: [5, 11], sortable: false}],
        buscadorExterno: "#buscadorExterno"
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