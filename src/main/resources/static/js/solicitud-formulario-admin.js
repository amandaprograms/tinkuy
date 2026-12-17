document.addEventListener("DOMContentLoaded", function () {
    let modalElement = document.getElementById("modalAccionSolicitud");
    let formElement = document.getElementById("formAccionSolicitud");
    let tituloElement = document.getElementById("modalAccionSolicitudTitulo");
    let preguntaElement = document.getElementById("modalAccionSolicitudPregunta");
    let detalleElement = document.getElementById("modalAccionSolicitudDetalle");

    let bloqueMotivoElement = document.getElementById("bloqueMotivoAccion");
    let etiquetaMotivoElement = document.getElementById("etiquetaMotivoAccion");
    let motivoInputElement = document.getElementById("motivoAccion");
    let btnConfirmarElement = document.getElementById("btnConfirmarAccionSolicitud");

    if (modalElement && formElement) {
        let limpiarEstadoModal = function () {
            formElement.removeAttribute("action");

            if (motivoInputElement) {
                motivoInputElement.value = "";
                motivoInputElement.required = false;
            }

            if (bloqueMotivoElement) {
                bloqueMotivoElement.classList.add("d-none");
            }
        };

        modalElement.addEventListener("show.bs.modal", function (event) {
            let triggerBtnElement = event.relatedTarget;
            limpiarEstadoModal();

            if (triggerBtnElement) {
                let accionAtributo = triggerBtnElement.getAttribute("data-accion");
                let accion = "";
                if (accionAtributo) {
                    accion = accionAtributo;
                }

                let urlAtributo = triggerBtnElement.getAttribute("data-url");
                let url = "";
                if (urlAtributo) {
                    url = urlAtributo;
                }

                if (url) {
                    formElement.setAttribute("action", url);
                }

                switch (accion) {
                    case "aceptar":
                        if (tituloElement) {
                            tituloElement.textContent = "Aprobar solicitud";
                        }
                        if (preguntaElement) {
                            preguntaElement.textContent = "¿Confirmas que deseas aceptar esta solicitud?";
                        }
                        if (detalleElement) {
                            detalleElement.textContent = "Se aprobará la solicitud y se actualizará el estado del animal y las candidaturas.";
                        }
                        if (btnConfirmarElement) {
                            btnConfirmarElement.textContent = "Aprobar solicitud";
                        }
                        break;
                    case "rechazar":
                        if (tituloElement) {
                            tituloElement.textContent = "Rechazar solicitud";
                        }
                        if (preguntaElement) {
                            preguntaElement.textContent = "¿Confirmas que deseas rechazar esta solicitud?";
                        }
                        if (detalleElement) {
                            detalleElement.textContent = "Puedes indicar el motivo del rechazo.";
                        }
                        if (bloqueMotivoElement) {
                            bloqueMotivoElement.classList.remove("d-none");
                        }
                        if (etiquetaMotivoElement) {
                            etiquetaMotivoElement.textContent = "Motivo de rechazo";
                        }
                        if (btnConfirmarElement) {
                            btnConfirmarElement.textContent = "Rechazar solicitud";
                        }
                        break;
                    case "cancelar":
                        if (tituloElement) {
                            tituloElement.textContent = "Cancelar solicitud";
                        }
                        if (preguntaElement) {
                            preguntaElement.textContent = "¿Confirmas que deseas cancelar esta solicitud?";
                        }
                        if (detalleElement) {
                            detalleElement.textContent = "Puedes indicar el motivo de la cancelación.";
                        }
                        if (bloqueMotivoElement) {
                            bloqueMotivoElement.classList.remove("d-none");
                        }
                        if (etiquetaMotivoElement) {
                            etiquetaMotivoElement.textContent = "Motivo de cancelación";
                        }
                        if (btnConfirmarElement) {
                            btnConfirmarElement.textContent = "Cancelar solicitud";
                        }
                        break;
                    default:
                        break;
                }
            }
        });

        modalElement.addEventListener("hidden.bs.modal", limpiarEstadoModal);
    }
});