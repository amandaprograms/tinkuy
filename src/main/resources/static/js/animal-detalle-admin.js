document.addEventListener("DOMContentLoaded", function () {
    let accionSelect = document.getElementById("accionDocumentoVinculante");
    let grupoAnulacion = document.getElementById("grupoMotivoAnulacion");
    let grupoResolucion = document.getElementById("grupoMotivoResolucion");
    let grupoExtincion = document.getElementById("grupoMotivoExtincion");
    let grupoFechaExtincion = document.getElementById("grupoFechaExtincion");
    let ubicacionSelect = document.getElementById("ubicacionActualDocumentoVinculante");
    let grupoPersona = document.getElementById("grupoPersonaUbicacion");
    let personaSelect = document.getElementById("personaIdDocumentoVinculante");
    let motivoAnulacionSelect = document.getElementById("motivoAnulacion");
    let motivoResolucionSelect = document.getElementById("motivoResolucion");
    let motivoExtincionSelect = document.getElementById("motivoExtincion");
    let fechaExtincionInput = document.getElementById("fechaExtincion");
    let motivoDetalleInput = document.getElementById("motivoAccionDocumentoVinculante");
    let labelMotivoDetalle = document.getElementById("labelMotivoDetalle");

    function actualizarDetalleObligatorio() {
        let accion = accionSelect.value;
        let esOtro = false;

        if (accion === "CANCELAR" && motivoAnulacionSelect !== null) {
            if (motivoAnulacionSelect.value === "OTRO") {
                esOtro = true;
            }
        } else if (accion === "RESOLVER" && motivoResolucionSelect !== null) {
            if (motivoResolucionSelect.value === "OTRO") {
                esOtro = true;
            }
        } else if (accion === "EXTINGUIR" && motivoExtincionSelect !== null) {
            if (motivoExtincionSelect.value === "OTRO") {
                esOtro = true;
            }
        }

        if (motivoDetalleInput !== null) {
            motivoDetalleInput.required = esOtro;
        }
        if (labelMotivoDetalle !== null) {
            if (esOtro) {
                labelMotivoDetalle.textContent = "Observaciones / detalle *";
            } else {
                labelMotivoDetalle.textContent = "Observaciones / detalle";
            }
        }
    }

    function actualizarVisibilidadAccion() {
        let accion = accionSelect.value;
        let esCancelar = false;
        let esResolver = false;
        let esExtinguir = false;

        if (accion === "CANCELAR") {
            esCancelar = true;
        }
        if (accion === "RESOLVER") {
            esResolver = true;
        }
        if (accion === "EXTINGUIR") {
            esExtinguir = true;
        }

        if (grupoAnulacion !== null) {
            grupoAnulacion.classList.toggle("d-none", !esCancelar);
        }
        if (grupoResolucion !== null) {
            grupoResolucion.classList.toggle("d-none", !esResolver);
        }
        if (grupoExtincion !== null) {
            grupoExtincion.classList.toggle("d-none", !esExtinguir);
        }
        if (grupoFechaExtincion !== null) {
            grupoFechaExtincion.classList.toggle("d-none", !esExtinguir);
        }

        if (motivoAnulacionSelect !== null) {
            motivoAnulacionSelect.required = esCancelar;
        }
        if (motivoResolucionSelect !== null) {
            motivoResolucionSelect.required = esResolver;
        }
        if (motivoExtincionSelect !== null) {
            motivoExtincionSelect.required = esExtinguir;
        }
        if (fechaExtincionInput !== null) {
            fechaExtincionInput.required = esExtinguir;
        }

        actualizarDetalleObligatorio();
    }

    function actualizarVisibilidadPersona() {
        let esOtroUbicacion = false;
        if (ubicacionSelect.value === "OTRO") {
            esOtroUbicacion = true;
        }
        if (grupoPersona !== null) {
            grupoPersona.classList.toggle("d-none", !esOtroUbicacion);
        }
        if (!esOtroUbicacion && personaSelect !== null) {
            personaSelect.value = "";
        }
    }

    if (accionSelect !== null && ubicacionSelect !== null) {
        accionSelect.addEventListener("change", actualizarVisibilidadAccion);
        ubicacionSelect.addEventListener("change", actualizarVisibilidadPersona);

        if (motivoAnulacionSelect !== null) {
            motivoAnulacionSelect.addEventListener("change", actualizarDetalleObligatorio);
        }
        if (motivoResolucionSelect !== null) {
            motivoResolucionSelect.addEventListener("change", actualizarDetalleObligatorio);
        }
        if (motivoExtincionSelect !== null) {
            motivoExtincionSelect.addEventListener("change", actualizarDetalleObligatorio);
        }

        actualizarVisibilidadAccion();
        actualizarVisibilidadPersona();
    }
});