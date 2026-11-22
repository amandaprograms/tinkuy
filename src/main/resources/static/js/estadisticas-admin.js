document.addEventListener("DOMContentLoaded", function () {
    let btnToggle = document.getElementById("btnToggleEstadisticas");
    let seccionEstadisticas = document.getElementById("seccionEstadisticas");
    let iconoOcultar = document.getElementById("iconoEstadisticasOcultar");
    let iconoMostrar = document.getElementById("iconoEstadisticasMostrar");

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

    if (storageDisponible() && localStorage.getItem("estadisticasOcultas") === "true") {
        seccionEstadisticas.classList.add("d-none");
        if (iconoOcultar) iconoOcultar.classList.add("d-none");
        if (iconoMostrar) iconoMostrar.classList.remove("d-none");
        document.documentElement.classList.remove("ocultar-estadisticas-init");
    } else {
        if (iconoOcultar) iconoOcultar.classList.remove("d-none");
        if (iconoMostrar) iconoMostrar.classList.add("d-none");
    }

    btnToggle.addEventListener("click", function () {
        if (seccionEstadisticas.classList.contains("d-none")) {
            seccionEstadisticas.classList.remove("d-none");
            if (iconoOcultar) iconoOcultar.classList.remove("d-none");
            if (iconoMostrar) iconoMostrar.classList.add("d-none");
            if (storageDisponible()) {
                localStorage.setItem("estadisticasOcultas", "false");
            }
        } else {
            seccionEstadisticas.classList.add("d-none");
            if (iconoOcultar) iconoOcultar.classList.add("d-none");
            if (iconoMostrar) iconoMostrar.classList.remove("d-none");
            if (storageDisponible()) {
                localStorage.setItem("estadisticasOcultas", "true");
            }
        }
    });
});