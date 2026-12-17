document.addEventListener("DOMContentLoaded", function () {
    let formAccion = document.getElementById("formAccionDocumentoVinculanteDetalle");
    let accionSelect = document.getElementById("accionDocumentoVinculante");

    let bloqueAnulacion = document.getElementById("bloqueMotivoAnulacion");
    let motivoAnulacionSelect = document.getElementById("motivoAnulacion");

    let bloqueResolucion = document.getElementById("bloqueMotivoResolucion");
    let motivoResolucionSelect = document.getElementById("motivoResolucion");

    let bloqueExtincion = document.getElementById("bloqueMotivoExtincion");
    let motivoExtincionSelect = document.getElementById("motivoExtincion");

    let bloqueFechaAccion = document.getElementById("bloqueFechaAccion");
    let fechaAccionVisible = document.getElementById("fechaAccionVisible");
    let fechaAccionHidden = document.getElementById("fechaAccionValor");
    if (fechaAccionHidden === null) {
        fechaAccionHidden = document.querySelector('input[name="fechaAccion"]');
    }
    let errorFechaAccion = document.getElementById("errorFechaAccion");
    let fechaFirmaReferenciaInput = document.getElementById("fechaFirmaReferenciaIso");

    let bloqueFallecimiento = document.getElementById("bloqueCamposFallecimientoDocumentoVinculante");
    let fechaFallecimientoInput = document.getElementById("fechaFallecimiento");
    let fechaFallecimientoEstimadaInput = document.getElementById("fechaFallecimientoEstimada");

    let modalEl = document.getElementById("modalConfirmarCierreDocumentoVinculante");
    let textoExtraFallecimiento = document.getElementById("textoExtraFallecimientoModal");
    let btnConfirmarModal = document.getElementById("btnConfirmarCierreDocumentoVinculante");

    let modalEntregaEl = document.getElementById("modalConfirmarEntrega");
    let formEntrega = document.getElementById("formConfirmarEntrega");
    let switchMomentoActualEntrega = document.getElementById("momentoActualEntrega");
    let fechaEntregaVisible = document.getElementById("fechaEntregaVisible");
    let fechaEntregaHidden = document.getElementById("fechaEntregaValor");
    if (fechaEntregaHidden === null && formEntrega !== null) {
        fechaEntregaHidden = formEntrega.querySelector('input[name="fechaEntrega"]');
    }
    let fechaEntregaBoton = document.getElementById("fechaEntregaBoton");
    let horaEntregaSelect = document.getElementById("horaEntregaHora");
    let minutoEntregaSelect = document.getElementById("horaEntregaMinuto");
    let horaEntregaHidden = document.getElementById("horaEntregaValor");
    if (horaEntregaHidden === null && formEntrega !== null) {
        horaEntregaHidden = formEntrega.querySelector('input[name="horaEntrega"]');
    }
    let errorEntregaEl = document.getElementById("errorFechaEntrega");

    let modalEsterilizacionEl = document.getElementById("modalConfirmarEsterilizacion");
    let formEsterilizacion = document.getElementById("formConfirmarEsterilizacion");
    let fechaEsterilizacionVisible = document.getElementById("fechaEsterilizacionAcreditadaVisible");
    let fechaEsterilizacionHidden = document.getElementById("fechaEsterilizacionAcreditadaValor");
    if (fechaEsterilizacionHidden === null && formEsterilizacion !== null) {
        fechaEsterilizacionHidden = formEsterilizacion.querySelector('input[name="fechaEsterilizacionAcreditada"]');
    }
    let errorEsterilizacionEl = document.getElementById("errorFechaEsterilizacionAcreditada");

    let confirmacionAceptada = false;
    let instanciaModal = null;

    if (modalEl !== null && typeof bootstrap !== "undefined" && bootstrap.Modal !== undefined) {
        instanciaModal = bootstrap.Modal.getOrCreateInstance(modalEl);
    }

    function obtenerHoyIso() {
        let hoy = new Date();
        let anio = hoy.getFullYear();
        let mes = String(hoy.getMonth() + 1).padStart(2, "0");
        let dia = String(hoy.getDate()).padStart(2, "0");
        let resultado = anio + "-" + mes + "-" + dia;
        return resultado;
    }

    function interpretarFechaVisibleIso(texto) {
        let textoBase = "";
        if (texto) {
            textoBase = texto;
        }
        let limpio = textoBase.trim().replace(/-/g, "/");
        let match = limpio.match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
        let resultado = "";
        if (match !== null) {
            let dia = Number(match[1]);
            let mes = Number(match[2]);
            let anio = Number(match[3]);
            let fecha = new Date(2000, 0, 1);
            fecha.setFullYear(anio, mes - 1, dia);
            if (fecha.getFullYear() === anio && fecha.getMonth() === mes - 1 && fecha.getDate() === dia) {
                resultado = String(anio).padStart(4, "0") + "-" + String(mes).padStart(2, "0") + "-" + String(dia).padStart(2, "0");
            }
        }
        return resultado;
    }

    function calendarioTieneErrorEnContenedor(contenedorPadre) {
        let tieneError = false;
        if (contenedorPadre !== null) {
            let leyenda = contenedorPadre.querySelector(".leyenda-campo");
            if (leyenda !== null && leyenda.classList.contains("texto-acento") && leyenda.textContent.trim() !== "") {
                tieneError = true;
            }
            let errorCalendario = contenedorPadre.querySelector("#errorFormatoFecha");
            if (errorCalendario !== null && !errorCalendario.hidden && !errorCalendario.classList.contains("d-none") && errorCalendario.textContent.trim() !== "") {
                tieneError = true;
            }
        }
        return tieneError;
    }

    function calendarioTieneErrorVisible() {
        let resultado = calendarioTieneErrorEnContenedor(bloqueFechaAccion);
        return resultado;
    }

    function mostrarErrorFechaAccion(mensaje) {
        if (fechaAccionVisible !== null) {
            fechaAccionVisible.classList.add("campo-error");
            fechaAccionVisible.setAttribute("aria-invalid", "true");
        }
        if (calendarioTieneErrorVisible()) {
            if (errorFechaAccion !== null) {
                errorFechaAccion.textContent = "";
                errorFechaAccion.classList.add("d-none");
                errorFechaAccion.hidden = true;
            }
        } else {
            if (errorFechaAccion !== null) {
                errorFechaAccion.textContent = mensaje;
                errorFechaAccion.classList.remove("d-none");
                errorFechaAccion.hidden = false;
            }
        }
    }

    function limpiarErrorFechaAccion() {
        if (fechaAccionVisible !== null) {
            fechaAccionVisible.classList.remove("campo-error");
            fechaAccionVisible.removeAttribute("aria-invalid");
        }
        if (errorFechaAccion !== null) {
            errorFechaAccion.textContent = "";
            errorFechaAccion.classList.add("d-none");
            errorFechaAccion.hidden = true;
        }
    }

    function validarFechaAccion() {
        let esValida = true;
        let acc = obtenerAccionSeleccionada();
        if (acc !== "" && fechaAccionHidden !== null) {
            let valorIso = "";
            if (fechaAccionHidden.value) {
                valorIso = fechaAccionHidden.value.trim();
            }
            let textoVisible = "";
            if (fechaAccionVisible !== null && fechaAccionVisible.value) {
                textoVisible = fechaAccionVisible.value.trim();
            }
            let hoyIso = obtenerHoyIso();

            if (valorIso === "") {
                let fechaVisibleIso = interpretarFechaVisibleIso(textoVisible);
                let fueraDeRango = false;
                if (fechaVisibleIso !== "" && fechaVisibleIso > hoyIso) {
                    fueraDeRango = true;
                }
                if (calendarioTieneErrorVisible() || fueraDeRango) {
                    if (errorFechaAccion !== null) {
                        errorFechaAccion.textContent = "";
                        errorFechaAccion.classList.add("d-none");
                        errorFechaAccion.hidden = true;
                    }
                    if (fechaAccionVisible !== null) {
                        fechaAccionVisible.classList.add("campo-error");
                        fechaAccionVisible.setAttribute("aria-invalid", "true");
                    }
                    esValida = false;
                } else {
                    if (textoVisible !== "") {
                        mostrarErrorFechaAccion("La fecha de la acción no es válida");
                    } else {
                        mostrarErrorFechaAccion("Debes indicar la fecha de la acción");
                    }
                    esValida = false;
                }
            } else if (valorIso > hoyIso) {
                mostrarErrorFechaAccion("La fecha de la acción no puede ser posterior a hoy");
                esValida = false;
            } else {
                limpiarErrorFechaAccion();
            }
        } else {
            limpiarErrorFechaAccion();
        }
        return esValida;
    }

    function sincronizarTiempoEnContenedor(contenedorTiempo) {
        if (contenedorTiempo !== null) {
            let selectHora = contenedorTiempo.querySelector("[data-tiempo-hora]");
            let selectMinuto = contenedorTiempo.querySelector("[data-tiempo-minuto]");
            let inputValor = contenedorTiempo.querySelector("[data-tiempo-valor]");

            if (selectHora !== null && selectMinuto !== null && inputValor !== null) {
                let h = "00";
                if (selectHora.value) {
                    h = selectHora.value;
                }
                let m = "00";
                if (selectMinuto.value) {
                    m = selectMinuto.value;
                }
                inputValor.value = h + ":" + m;
            }
        }
    }

    function establecerHoraActualEnContenedor(contenedorTiempo) {
        if (contenedorTiempo !== null) {
            let selectHora = contenedorTiempo.querySelector("[data-tiempo-hora]");
            let selectMinuto = contenedorTiempo.querySelector("[data-tiempo-minuto]");
            if (selectHora !== null && selectMinuto !== null) {
                let ahora = new Date();
                let horaStr = String(ahora.getHours()).padStart(2, "0");
                let minutoActual = ahora.getMinutes();

                let valorMinutoElegido = null;
                let menorDiferencia = Infinity;

                for (let opcion of selectMinuto.options) {
                    let minOpcion = parseInt(opcion.value, 10);
                    if (!Number.isNaN(minOpcion)) {
                        let diferencia = Math.abs(minOpcion - minutoActual);
                        if (diferencia < menorDiferencia) {
                            menorDiferencia = diferencia;
                            valorMinutoElegido = opcion.value;
                        }
                    }
                }

                selectHora.value = horaStr;
                if (valorMinutoElegido !== null) {
                    selectMinuto.value = valorMinutoElegido;
                }

                sincronizarTiempoEnContenedor(contenedorTiempo);
            }
        }
    }

    function actualizarEstadoControlesFechaHoraEntrega() {
        let desactivar = false;
        if (switchMomentoActualEntrega !== null && switchMomentoActualEntrega.checked) {
            desactivar = true;
        }

        if (fechaEntregaVisible !== null) {
            fechaEntregaVisible.disabled = desactivar;
        }
        if (fechaEntregaHidden !== null) {
            fechaEntregaHidden.disabled = desactivar;
        }
        if (fechaEntregaBoton !== null) {
            fechaEntregaBoton.disabled = desactivar;
        }
        if (horaEntregaSelect !== null) {
            horaEntregaSelect.disabled = desactivar;
        }
        if (minutoEntregaSelect !== null) {
            minutoEntregaSelect.disabled = desactivar;
        }
        if (horaEntregaHidden !== null) {
            horaEntregaHidden.disabled = desactivar;
        }
        if (desactivar) {
            limpiarErrorEntrega();
        }
    }

    function mostrarErrorEntrega(mensaje) {
        if (fechaEntregaVisible !== null) {
            fechaEntregaVisible.classList.add("campo-error");
            fechaEntregaVisible.setAttribute("aria-invalid", "true");
        }
        if (calendarioTieneErrorEnContenedor(formEntrega)) {
            if (errorEntregaEl !== null) {
                errorEntregaEl.textContent = "";
                errorEntregaEl.classList.add("d-none");
                errorEntregaEl.hidden = true;
            }
        } else {
            if (errorEntregaEl !== null) {
                errorEntregaEl.textContent = mensaje;
                errorEntregaEl.classList.remove("d-none");
                errorEntregaEl.hidden = false;
            }
        }
    }

    function limpiarErrorEntrega() {
        if (fechaEntregaVisible !== null) {
            fechaEntregaVisible.classList.remove("campo-error");
            fechaEntregaVisible.removeAttribute("aria-invalid");
        }
        if (errorEntregaEl !== null) {
            errorEntregaEl.textContent = "";
            errorEntregaEl.classList.add("d-none");
            errorEntregaEl.hidden = true;
        }
    }

    function validarFechaEntrega() {
        let esValida = true;
        let momentoActualActivo = false;
        if (switchMomentoActualEntrega !== null && switchMomentoActualEntrega.checked) {
            momentoActualActivo = true;
        }

        if (momentoActualActivo) {
            limpiarErrorEntrega();
        } else if (fechaEntregaHidden !== null) {
            let valorIso = "";
            if (fechaEntregaHidden.value) {
                valorIso = fechaEntregaHidden.value.trim();
            }
            let textoVisible = "";
            if (fechaEntregaVisible !== null && fechaEntregaVisible.value) {
                textoVisible = fechaEntregaVisible.value.trim();
            }
            let fechaFirmaIso = "";
            if (fechaFirmaReferenciaInput !== null && fechaFirmaReferenciaInput.value) {
                fechaFirmaIso = fechaFirmaReferenciaInput.value.trim();
            }

            if (valorIso === "") {
                let fechaVisibleIso = interpretarFechaVisibleIso(textoVisible);
                if (fechaVisibleIso !== "" && fechaFirmaIso !== "" && fechaVisibleIso < fechaFirmaIso) {
                    mostrarErrorEntrega("La fecha de entrega debe ser posterior o igual a la fecha de firma del contrato.");
                    esValida = false;
                } else if (textoVisible !== "") {
                    mostrarErrorEntrega("La fecha de entrega no es válida.");
                    esValida = false;
                } else {
                    mostrarErrorEntrega("Debes indicar la fecha de entrega.");
                    esValida = false;
                }
            } else if (fechaFirmaIso !== "" && valorIso < fechaFirmaIso) {
                mostrarErrorEntrega("La fecha de entrega debe ser posterior o igual a la fecha de firma del contrato.");
                esValida = false;
            } else {
                limpiarErrorEntrega();
            }
        }
        return esValida;
    }

    function mostrarErrorEsterilizacion(mensaje) {
        if (fechaEsterilizacionVisible !== null) {
            fechaEsterilizacionVisible.classList.add("campo-error");
            fechaEsterilizacionVisible.setAttribute("aria-invalid", "true");
        }
        if (calendarioTieneErrorEnContenedor(formEsterilizacion)) {
            if (errorEsterilizacionEl !== null) {
                errorEsterilizacionEl.textContent = "";
                errorEsterilizacionEl.classList.add("d-none");
                errorEsterilizacionEl.hidden = true;
            }
        } else {
            if (errorEsterilizacionEl !== null) {
                errorEsterilizacionEl.textContent = mensaje;
                errorEsterilizacionEl.classList.remove("d-none");
                errorEsterilizacionEl.hidden = false;
            }
        }
    }

    function limpiarErrorEsterilizacion() {
        if (fechaEsterilizacionVisible !== null) {
            fechaEsterilizacionVisible.classList.remove("campo-error");
            fechaEsterilizacionVisible.removeAttribute("aria-invalid");
        }
        if (errorEsterilizacionEl !== null) {
            errorEsterilizacionEl.textContent = "";
            errorEsterilizacionEl.classList.add("d-none");
            errorEsterilizacionEl.hidden = true;
        }
    }

    function validarFechaEsterilizacion() {
        let esValida = true;
        if (fechaEsterilizacionHidden !== null) {
            let valorIso = "";
            if (fechaEsterilizacionHidden.value) {
                valorIso = fechaEsterilizacionHidden.value.trim();
            }
            let textoVisible = "";
            if (fechaEsterilizacionVisible !== null && fechaEsterilizacionVisible.value) {
                textoVisible = fechaEsterilizacionVisible.value.trim();
            }
            let hoyIso = obtenerHoyIso();

            if (valorIso === "") {
                let fechaVisibleIso = interpretarFechaVisibleIso(textoVisible);
                if (fechaVisibleIso !== "" && fechaVisibleIso > hoyIso) {
                    mostrarErrorEsterilizacion("La fecha no puede ser posterior a hoy");
                    esValida = false;
                } else if (textoVisible !== "") {
                    mostrarErrorEsterilizacion("La fecha de esterilización no es válida");
                    esValida = false;
                } else {
                    mostrarErrorEsterilizacion("Debes indicar la fecha de esterilización");
                    esValida = false;
                }
            } else if (valorIso > hoyIso) {
                mostrarErrorEsterilizacion("La fecha no puede ser posterior a hoy");
                esValida = false;
            } else {
                limpiarErrorEsterilizacion();
            }
        }
        return esValida;
    }

    function configurarCampo(bloqueEl, campoEl, mostrar) {
        if (bloqueEl !== null) {
            if (mostrar) {
                bloqueEl.classList.remove("d-none");
            } else {
                bloqueEl.classList.add("d-none");
            }
        }
        if (campoEl !== null) {
            if (mostrar) {
                campoEl.disabled = false;
                campoEl.required = true;
            } else {
                campoEl.disabled = true;
                campoEl.required = false;
                campoEl.value = "";
            }
        }
    }

    function configurarFechaAccion(mostrar) {
        if (bloqueFechaAccion !== null) {
            if (mostrar) {
                bloqueFechaAccion.classList.remove("d-none");
            } else {
                bloqueFechaAccion.classList.add("d-none");
            }
        }
        if (fechaAccionVisible !== null) {
            if (mostrar) {
                fechaAccionVisible.disabled = false;
                fechaAccionVisible.required = true;
            } else {
                fechaAccionVisible.disabled = true;
                fechaAccionVisible.required = false;
                fechaAccionVisible.value = "";
            }
        }
        if (fechaAccionHidden !== null) {
            if (mostrar) {
                fechaAccionHidden.disabled = false;
            } else {
                fechaAccionHidden.disabled = true;
                fechaAccionHidden.value = "";
            }
        }
        if (!mostrar) {
            limpiarErrorFechaAccion();
        }
    }

    function obtenerAccionSeleccionada() {
        let valor = "";
        if (accionSelect !== null) {
            valor = accionSelect.value;
        }
        return valor;
    }

    function obtenerMotivoExtincionSeleccionado() {
        let valor = "";
        if (motivoExtincionSelect !== null) {
            valor = motivoExtincionSelect.value;
        }
        return valor;
    }

    function esCierreDocumentoVinculante() {
        let resultado = false;
        let acc = obtenerAccionSeleccionada();
        if (acc === "ANULAR" || acc === "RESOLVER" || acc === "EXTINGUIR") {
            resultado = true;
        }
        return resultado;
    }

    function esExtincionPorFallecimiento() {
        let resultado = false;
        let acc = obtenerAccionSeleccionada();
        let motivoExt = obtenerMotivoExtincionSeleccionado();
        if (acc === "EXTINGUIR" && motivoExt === "FALLECIMIENTO_ANIMAL") {
            resultado = true;
        }
        return resultado;
    }

    function copiarFechaAccionSiVacia() {
        if (fechaFallecimientoInput !== null && fechaFallecimientoInput.value === "" && fechaAccionHidden !== null && fechaAccionHidden.value !== "") {
            fechaFallecimientoInput.value = fechaAccionHidden.value;
        }
    }

    function actualizarCamposFallecimiento() {
        let mostrarFallecimiento = esExtincionPorFallecimiento();
        if (bloqueFallecimiento !== null) {
            if (mostrarFallecimiento) {
                bloqueFallecimiento.classList.remove("d-none");
            } else {
                bloqueFallecimiento.classList.add("d-none");
            }
        }
        if (fechaFallecimientoInput !== null) {
            if (mostrarFallecimiento) {
                fechaFallecimientoInput.disabled = false;
                fechaFallecimientoInput.required = true;
                copiarFechaAccionSiVacia();
            } else {
                fechaFallecimientoInput.disabled = true;
                fechaFallecimientoInput.required = false;
                fechaFallecimientoInput.value = "";
            }
        }
        if (fechaFallecimientoEstimadaInput !== null) {
            if (mostrarFallecimiento) {
                fechaFallecimientoEstimadaInput.disabled = false;
            } else {
                fechaFallecimientoEstimadaInput.disabled = true;
                fechaFallecimientoEstimadaInput.checked = false;
            }
        }
        if (textoExtraFallecimiento !== null) {
            if (mostrarFallecimiento) {
                textoExtraFallecimiento.classList.remove("d-none");
            } else {
                textoExtraFallecimiento.classList.add("d-none");
            }
        }
        confirmacionAceptada = false;
    }

    function actualizarCamposPorAccion() {
        let acc = obtenerAccionSeleccionada();
        let hayAccion = false;
        if (acc !== "") {
            hayAccion = true;
        }
        let esAnular = false;
        if (acc === "ANULAR") {
            esAnular = true;
        }
        let esResolver = false;
        if (acc === "RESOLVER") {
            esResolver = true;
        }
        let esExtinguir = false;
        if (acc === "EXTINGUIR") {
            esExtinguir = true;
        }

        confirmacionAceptada = false;

        configurarCampo(bloqueAnulacion, motivoAnulacionSelect, esAnular);
        configurarCampo(bloqueResolucion, motivoResolucionSelect, esResolver);
        configurarCampo(bloqueExtincion, motivoExtincionSelect, esExtinguir);
        configurarFechaAccion(hayAccion);
        actualizarCamposFallecimiento();
    }

    function enviarFormularioConfirmado() {
        if (formAccion !== null) {
            if (typeof formAccion.requestSubmit === "function") {
                formAccion.requestSubmit();
            } else {
                formAccion.submit();
            }
        }
    }

    function mostrarModalCierre() {
        if (instanciaModal !== null) {
            instanciaModal.show();
        } else {
            let mensaje = "Esta acción cerrará el contrato y es una situación irreversible en el sistema. ¿Deseas continuar?";
            if (esExtincionPorFallecimiento()) {
                mensaje = mensaje + " Además, el animal se marcará como fallecido en el sistema de forma irreversible.";
            }
            let acepta = window.confirm(mensaje);
            if (acepta) {
                confirmacionAceptada = true;
                enviarFormularioConfirmado();
            }
        }
    }

    if (accionSelect !== null) {
        accionSelect.addEventListener("change", actualizarCamposPorAccion);
    }

    if (motivoExtincionSelect !== null) {
        motivoExtincionSelect.addEventListener("change", actualizarCamposFallecimiento);
    }

    if (fechaAccionVisible !== null) {
        fechaAccionVisible.addEventListener("input", limpiarErrorFechaAccion);
        fechaAccionVisible.addEventListener("blur", validarFechaAccion);
    }

    if (fechaAccionHidden !== null) {
        fechaAccionHidden.addEventListener("change", function () {
            validarFechaAccion();
            if (esExtincionPorFallecimiento()) {
                copiarFechaAccionSiVacia();
            }
        });
    }

    if (formAccion !== null) {
        formAccion.addEventListener("submit", function (event) {
            if (!validarFechaAccion()) {
                event.preventDefault();
                if (fechaAccionVisible !== null) {
                    fechaAccionVisible.focus();
                }
            } else if (!confirmacionAceptada && esCierreDocumentoVinculante()) {
                event.preventDefault();
                mostrarModalCierre();
            }
        });
    }

    if (btnConfirmarModal !== null) {
        btnConfirmarModal.addEventListener("click", function () {
            if (!validarFechaAccion()) {
                if (instanciaModal !== null) {
                    instanciaModal.hide();
                }
                if (fechaAccionVisible !== null) {
                    fechaAccionVisible.focus();
                }
            } else {
                confirmacionAceptada = true;
                if (instanciaModal !== null) {
                    instanciaModal.hide();
                }
                enviarFormularioConfirmado();
            }
        });
    }

    if (modalEntregaEl !== null) {
        let contenedorTiempoEntrega = modalEntregaEl.querySelector("[data-tiempo]");
        if (contenedorTiempoEntrega !== null) {
            if (horaEntregaSelect !== null) {
                horaEntregaSelect.addEventListener("change", function () {
                    sincronizarTiempoEnContenedor(contenedorTiempoEntrega);
                });
            }
            if (minutoEntregaSelect !== null) {
                minutoEntregaSelect.addEventListener("change", function () {
                    sincronizarTiempoEnContenedor(contenedorTiempoEntrega);
                });
            }
        }

        if (switchMomentoActualEntrega !== null) {
            switchMomentoActualEntrega.addEventListener("change", function () {
                actualizarEstadoControlesFechaHoraEntrega();
                if (!switchMomentoActualEntrega.checked && contenedorTiempoEntrega !== null) {
                    establecerHoraActualEnContenedor(contenedorTiempoEntrega);
                }
            });
        }

        modalEntregaEl.addEventListener("show.bs.modal", function () {
            if (switchMomentoActualEntrega !== null) {
                switchMomentoActualEntrega.checked = true;
            }
            limpiarErrorEntrega();
            if (contenedorTiempoEntrega !== null) {
                establecerHoraActualEnContenedor(contenedorTiempoEntrega);
            }
            actualizarEstadoControlesFechaHoraEntrega();
        });

        modalEntregaEl.addEventListener("shown.bs.modal", function () {
            if (switchMomentoActualEntrega !== null) {
                switchMomentoActualEntrega.focus();
            } else if (fechaEntregaVisible !== null) {
                fechaEntregaVisible.focus();
            }
        });
    }

    if (fechaEntregaVisible !== null) {
        fechaEntregaVisible.addEventListener("input", limpiarErrorEntrega);
        fechaEntregaVisible.addEventListener("blur", validarFechaEntrega);
    }

    if (fechaEntregaHidden !== null) {
        fechaEntregaHidden.addEventListener("change", validarFechaEntrega);
    }

    if (formEntrega !== null) {
        formEntrega.addEventListener("submit", function (event) {
            let contenedorTiempoEntrega = null;
            if (modalEntregaEl !== null) {
                contenedorTiempoEntrega = modalEntregaEl.querySelector("[data-tiempo]");
            }
            sincronizarTiempoEnContenedor(contenedorTiempoEntrega);
            if (!validarFechaEntrega()) {
                event.preventDefault();
                if (fechaEntregaVisible !== null) {
                    fechaEntregaVisible.focus();
                }
            }
        });
    }

    if (modalEsterilizacionEl !== null && fechaEsterilizacionVisible !== null) {
        modalEsterilizacionEl.addEventListener("shown.bs.modal", function () {
            limpiarErrorEsterilizacion();
            fechaEsterilizacionVisible.focus();
        });
    }

    if (fechaEsterilizacionVisible !== null) {
        fechaEsterilizacionVisible.addEventListener("input", limpiarErrorEsterilizacion);
        fechaEsterilizacionVisible.addEventListener("blur", validarFechaEsterilizacion);
    }

    if (fechaEsterilizacionHidden !== null) {
        fechaEsterilizacionHidden.addEventListener("change", validarFechaEsterilizacion);
    }

    if (formEsterilizacion !== null) {
        formEsterilizacion.addEventListener("submit", function (event) {
            if (!validarFechaEsterilizacion()) {
                event.preventDefault();
                if (fechaEsterilizacionVisible !== null) {
                    fechaEsterilizacionVisible.focus();
                }
            }
        });
    }

    actualizarCamposPorAccion();
    actualizarEstadoControlesFechaHoraEntrega();
});