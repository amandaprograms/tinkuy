document.addEventListener("DOMContentLoaded", function () {
    requestAnimationFrame(function () {
        let tabla = initCustomDataTable("#tablaSolicitudesAdmin", {
            searchable: true,
            perPage: 5,
            columns: [{select: [0, 7], sortable: false}],
            buscadorExterno: "#buscadorExterno"
        });

        if (!tabla) {
            let elementoTabla = document.querySelector("#tablaSolicitudesAdmin");
            let eventoTabla = new CustomEvent("tablaAdminInicializada", {
                detail: {
                    selector: "#tablaSolicitudesAdmin",
                    elemento: elementoTabla
                }
            });
            document.dispatchEvent(eventoTabla);
        }
    });
});