document.addEventListener("DOMContentLoaded", function () {
    let modalDocumentos = document.getElementById("modalDocumentos");
    if (modalDocumentos) {
        modalDocumentos.addEventListener("show.bs.modal", function (event) {
            let boton = event.relatedTarget;
            if (boton && boton.dataset.tipo) {
                let tipo = boton.dataset.tipo;
                let titulo = modalDocumentos.querySelector("#tituloModalDocumentos");
                let documentosAdopcion = modalDocumentos.querySelector("#documentosAdopcionModal");
                let documentosAcogida = modalDocumentos.querySelector("#documentosAcogidaModal");

                if (tipo === "adopcion") {
                    documentosAdopcion.classList.remove("d-none");
                    documentosAcogida.classList.add("d-none");
                    titulo.textContent = "Documentos de adopción";
                } else {
                    documentosAdopcion.classList.add("d-none");
                    documentosAcogida.classList.remove("d-none");
                    titulo.textContent = "Documentos de acogida";
                }
            }
        });
    }
});