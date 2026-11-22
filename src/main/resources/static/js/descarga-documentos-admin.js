let modalDocumentos = document.getElementById("modalDocumentos");

if (modalDocumentos) {
    modalDocumentos.addEventListener("show.bs.modal", function (event) {
        let boton = event.relatedTarget;

        if (!boton || !boton.dataset.tipo) {
            return;
        }

        let tipo = boton.dataset.tipo;

        let titulo = modalDocumentos.querySelector("#tituloModalDocumentos");
        let documentosAdopcion = modalDocumentos.querySelector("#documentosAdopcionModal");
        let documentosAcogida = modalDocumentos.querySelector("#documentosAcogidaModal");

        documentosAdopcion.classList.toggle("d-none", tipo !== "adopcion");
        documentosAcogida.classList.toggle("d-none", tipo !== "acogida");

        if (tipo === "adopcion") {
            titulo.textContent = "Documentos de adopción";
        } else {
            titulo.textContent = "Documentos de acogida";
        }
    });
}
