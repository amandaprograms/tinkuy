document.addEventListener("DOMContentLoaded", function () {
    let miTabla = initCustomDataTable("#tablaAnimalesAdmin", {
        searchable: true,
        perPage: 5,
        firstLast: true,
        firstText: "Primero",
        lastText: "Último",
        prevText: "‹",
        nextText: "›",
        columns: [{select: [5, 11], sortable: false}],
        labels: {
            perPage: "registros por página",
            noRows: "No se encontraron resultados",
            info: "Mostrando {start} a {end} de {rows} registros",
        }
    });

    if (!miTabla) return;

    let inputExterno = document.querySelector("#buscadorExterno");
    if (inputExterno) {
        inputExterno.addEventListener("input", function (e) {
            miTabla.search(e.target.value);

            setTimeout(() => {
                let wrapper = document.querySelector("#tablaAnimalesAdmin").closest(".datatable-wrapper");
                if (wrapper) {
                    let infoDiv = wrapper.querySelector(".datatable-empty");
                    if (infoDiv) {
                        infoDiv.textContent = "No se encontraron resultados";
                    }
                }
            }, 50);
        });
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