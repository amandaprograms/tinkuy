(function () {
    try {
        if (localStorage.getItem("tinkuy.panel.estadisticas.oculto") === "true") {
            document.documentElement.classList.add("ocultar-estadisticas-init");
        }

        if (localStorage.getItem("tinkuy.panel.filtros.oculto") !== "false") {
            document.documentElement.classList.add("ocultar-filtros-init");
        }

        if (localStorage.getItem("tinkuy.filtros.animales") !== null) {
            document.documentElement.classList.add("ocultar-tabla-filtros-init");
        }

    } catch (error) {
        // Sin acceso a localStorage
    }
})();
