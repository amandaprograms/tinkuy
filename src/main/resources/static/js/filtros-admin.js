document.addEventListener("DOMContentLoaded", function () {
    let btnToggle = document.getElementById("btnToggleFiltros");
    let panelFiltros = document.getElementById("panelFiltros");
    let iconoDesplegar = document.getElementById("iconoFiltrosDesplegar");
    let iconoPlegar = document.getElementById("iconoFiltrosPlegar");

    function storageDisponible() {
        try {
            let x = "__tinkuy_test__";
            localStorage.setItem(x, x);
            localStorage.removeItem(x);
            return true;
        } catch (e) {
            return false;
        }
    }

    let ocultos = storageDisponible() &&
        localStorage.getItem("filtrosOcultos") !== "false";

    if (ocultos) {
        panelFiltros.classList.add("d-none");
        if (iconoDesplegar) iconoDesplegar.classList.remove("d-none");
        if (iconoPlegar) iconoPlegar.classList.add("d-none");
    } else {
        panelFiltros.classList.remove("d-none");
        if (iconoDesplegar) iconoDesplegar.classList.add("d-none");
        if (iconoPlegar) iconoPlegar.classList.remove("d-none");
    }

    panelFiltros.classList.remove("filtros-ocultos-init");

    btnToggle.addEventListener("click", function () {
        if (panelFiltros.classList.contains("d-none")) {
            panelFiltros.classList.remove("d-none");
            if (iconoDesplegar) iconoDesplegar.classList.add("d-none");
            if (iconoPlegar) iconoPlegar.classList.remove("d-none");

            if (storageDisponible()) {
                localStorage.setItem("filtrosOcultos", "false");
            }
        } else {
            panelFiltros.classList.add("d-none");
            if (iconoDesplegar) iconoDesplegar.classList.remove("d-none");
            if (iconoPlegar) iconoPlegar.classList.add("d-none");

            if (storageDisponible()) {
                localStorage.setItem("filtrosOcultos", "true");
            }
        }
    });

    let formulario = panelFiltros.closest("form");

    if (formulario) {
        formulario.addEventListener("submit", function () {
            if (storageDisponible()) {
                localStorage.setItem("filtrosOcultos", "false");
            }
        });
    }

    let botonBorrar = document.querySelector(
        'a[href*="/animales/sinfiltros"]'
    );

    if (botonBorrar) {
        botonBorrar.addEventListener("click", function () {
            if (storageDisponible()) {
                localStorage.setItem("filtrosOcultos", "false");
            }
        });
    }
});