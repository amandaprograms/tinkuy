document.addEventListener("DOMContentLoaded", function () {

    requestAnimationFrame(function () {

        let tabla = initCustomDataTable("#tablaUsuariosAdmin", {
            searchable: true,
            perPage: 5,
            columns: [{select: [0, 8], sortable: false}],
            buscadorExterno: "#buscadorExterno"
        });

        if (tabla) {
            tabla.on("datatable.init", function () {
                document.documentElement.classList.add("tabla-usuarios-lista");
            });
        }

    });

});