document.addEventListener("DOMContentLoaded", function () {
    function sincronizarEstadoTarjetaDesactivada(tarjeta, excluirIds) {
        if (tarjeta !== null) {
            let excluidos = [];
            if (excluirIds) {
                excluidos = excluirIds;
            }
            let controles = tarjeta.querySelectorAll("input, select, textarea, button");
            for (let control of controles) {
                let estaExcluido = false;
                for (let excluidoId of excluidos) {
                    if (control.id === excluidoId) {
                        estaExcluido = true;
                    }
                }
                if (estaExcluido === false) {
                    if (tarjeta.classList.contains("tarjeta-desactivada")) {
                        if (control.dataset.deshabilitadoPrevio === undefined) {
                            if (control.disabled) {
                                control.dataset.deshabilitadoPrevio = "true";
                            } else {
                                control.dataset.deshabilitadoPrevio = "false";
                            }
                        }
                        control.disabled = true;
                    } else {
                        if (control.dataset.deshabilitadoPrevio !== undefined) {
                            if (control.dataset.deshabilitadoPrevio === "true") {
                                control.disabled = true;
                            } else {
                                control.disabled = false;
                            }
                            delete control.dataset.deshabilitadoPrevio;
                        } else {
                            control.disabled = false;
                        }
                    }
                }
            }
        }
    }

    let especieSelect = document.getElementById("especie");
    let razaSelect = document.getElementById("raza");

    if (especieSelect !== null && razaSelect !== null) {
        let elementosRaza = razaSelect.querySelectorAll("option[data-especie-id]");
        let opcionesRaza = [];
        for (let elementoRaza of elementosRaza) {
            opcionesRaza.push(elementoRaza);
        }

        function actualizarRazas(mantenerSeleccion) {
            let especieId = especieSelect.value;
            let razaSeleccionada = "";
            if (mantenerSeleccion) {
                razaSeleccionada = razaSelect.value;
            }
            razaSelect.innerHTML = "";
            let opcionInicial = document.createElement("option");
            opcionInicial.value = "";
            opcionInicial.disabled = true;
            opcionInicial.selected = true;
            opcionInicial.textContent = "Selecciona una raza";
            razaSelect.appendChild(opcionInicial);

            if (especieId !== "") {
                razaSelect.disabled = false;
                for (let opcion of opcionesRaza) {
                    if (opcion.dataset.especieId === especieId) {
                        razaSelect.appendChild(opcion);
                    }
                }
                let razaExiste = false;
                if (mantenerSeleccion && razaSeleccionada !== "") {
                    for (let opcionActual of razaSelect.options) {
                        if (opcionActual.value === razaSeleccionada) {
                            razaExiste = true;
                        }
                    }
                }
                if (razaExiste) {
                    razaSelect.value = razaSeleccionada;
                } else {
                    razaSelect.value = "";
                }
            } else {
                razaSelect.disabled = true;
                razaSelect.value = "";
                razaSelect.classList.remove("campo-error");
                razaSelect.setAttribute("aria-invalid", "false");
                razaSelect.removeAttribute("aria-describedby");
                let errorRaza = document.getElementById("errorRaza");
                if (errorRaza !== null) {
                    errorRaza.remove();
                }
            }
        }

        especieSelect.addEventListener("change", function () {
            actualizarRazas(false);
        });

        actualizarRazas(true);
    }

    let contenedorPpp = document.getElementById("contenedorPpp");
    let pppSelect = document.getElementById("ppp");

    if (especieSelect !== null && contenedorPpp !== null && pppSelect !== null) {
        function actualizarCampoPpp() {
            let esPerro = false;
            if (especieSelect.selectedIndex >= 0) {
                let opcionSeleccionada = especieSelect.options[especieSelect.selectedIndex];
                if (opcionSeleccionada && opcionSeleccionada.dataset.especiePerro === "true") {
                    esPerro = true;
                }
            }
            if (esPerro) {
                contenedorPpp.classList.remove("d-none");
            } else {
                contenedorPpp.classList.add("d-none");
                pppSelect.value = "";
            }
        }

        especieSelect.addEventListener("change", function () {
            actualizarCampoPpp();
        });

        actualizarCampoPpp();
    }

    let urgente = document.getElementById("urgente");
    let motivoUrgencia = document.getElementById("motivoUrgencia");
    let detalleUrgencia = document.getElementById("detalleUrgencia");
    let tarjetaUrgencia = document.getElementById("tarjetaUrgencia");
    let fallecido = document.getElementById("fallecido");

    let urgenteInicial = false;
    let motivoUrgenciaInicial = "";
    let detalleUrgenciaInicial = "";
    let urgenciaModificada = false;

    if (urgente !== null) {
        if (urgente.checked) {
            urgenteInicial = true;
        } else {
            urgenteInicial = false;
        }
    }

    if (motivoUrgencia !== null) {
        motivoUrgenciaInicial = motivoUrgencia.value;
    }

    if (detalleUrgencia !== null) {
        detalleUrgenciaInicial = detalleUrgencia.value;
    }

    function actualizarEstiloUrgencia() {
        if (tarjetaUrgencia !== null && urgente !== null) {
            let tituloTarjetaUrgencia = tarjetaUrgencia.querySelector(".titulo-tarjeta");
            if (urgente.checked) {
                tarjetaUrgencia.classList.add("tarjeta-urgente");
                tarjetaUrgencia.classList.remove("tarjeta-desactivada");
                if (tituloTarjetaUrgencia !== null) {
                    tituloTarjetaUrgencia.classList.add("titulo-tarjeta-urgente");
                }
            } else {
                tarjetaUrgencia.classList.remove("tarjeta-urgente");
                tarjetaUrgencia.classList.add("tarjeta-desactivada");
                if (tituloTarjetaUrgencia !== null) {
                    tituloTarjetaUrgencia.classList.remove("titulo-tarjeta-urgente");
                }
            }

            sincronizarEstadoTarjetaDesactivada(tarjetaUrgencia, ["urgente"]);

            if (urgente.checked) {
                if (motivoUrgencia !== null) {
                    motivoUrgencia.disabled = false;
                }
                if (detalleUrgencia !== null) {
                    detalleUrgencia.disabled = false;
                }
            } else {
                if (motivoUrgencia !== null) {
                    motivoUrgencia.disabled = true;
                }
                if (detalleUrgencia !== null) {
                    detalleUrgencia.disabled = true;
                }
            }

            if (fallecido !== null && fallecido.checked) {
                urgente.disabled = true;
            } else {
                urgente.disabled = false;
            }
        }
    }

    if (urgente !== null && motivoUrgencia !== null && detalleUrgencia !== null) {
        function actualizarCamposUrgencia() {
            if (urgente.checked) {
                motivoUrgencia.disabled = false;
                detalleUrgencia.disabled = false;
            } else {
                motivoUrgencia.disabled = true;
                detalleUrgencia.disabled = true;
                motivoUrgencia.value = "";
                detalleUrgencia.value = "";
            }
        }

        urgente.addEventListener("change", function () {
            urgenciaModificada = true;
            actualizarCamposUrgencia();
            actualizarEstiloUrgencia();
        });

        motivoUrgencia.addEventListener("change", function () {
            urgenciaModificada = true;
        });

        detalleUrgencia.addEventListener("input", function () {
            urgenciaModificada = true;
        });

        actualizarCamposUrgencia();
        actualizarEstiloUrgencia();
    }

    let fechaNacimiento = document.getElementById("fechaNacimiento");
    let fechaNacimientoEstimada = document.getElementById("fechaNacimientoEstimada");

    if (fechaNacimiento !== null && fechaNacimientoEstimada !== null) {
        function actualizarFechaNacimientoEstimada() {
            if (fechaNacimiento.value !== "") {
                fechaNacimientoEstimada.disabled = false;
            } else {
                fechaNacimientoEstimada.disabled = true;
                fechaNacimientoEstimada.checked = false;
            }
        }

        fechaNacimiento.addEventListener("change", function () {
            actualizarFechaNacimientoEstimada();
        });

        actualizarFechaNacimientoEstimada();
    }

    let camposFallecimiento = document.getElementById("camposFallecimiento");
    let fechaFallecimiento = document.getElementById("fechaFallecimiento");
    let fechaFallecimientoEstimada = document.getElementById("fechaFallecimientoEstimada");

    if (fallecido !== null && camposFallecimiento !== null && fechaFallecimiento !== null && fechaFallecimientoEstimada !== null) {
        function actualizarCamposFallecimiento() {
            if (tarjetaUrgencia !== null) {
                if (fallecido.checked) {
                    tarjetaUrgencia.classList.add("animal-fallecido");
                } else {
                    tarjetaUrgencia.classList.remove("animal-fallecido");
                }
            }

            if (urgente !== null) {
                let valorUrgenciaOculto = document.getElementById("valorUrgenciaOculto");
                if (fallecido.checked) {
                    let urgenciaCambiada = false;
                    if (urgenteInicial) {
                        if (urgenciaModificada) {
                            urgenciaCambiada = true;
                        }
                        if (urgente.checked === false) {
                            urgenciaCambiada = true;
                        }
                        if (motivoUrgencia.value !== motivoUrgenciaInicial) {
                            urgenciaCambiada = true;
                        }
                        if (detalleUrgencia.value !== detalleUrgenciaInicial) {
                            urgenciaCambiada = true;
                        }
                        if (urgenciaCambiada) {
                            urgente.checked = false;
                            if (motivoUrgencia !== null) {
                                motivoUrgencia.value = "";
                                motivoUrgencia.disabled = true;
                            }
                            if (detalleUrgencia !== null) {
                                detalleUrgencia.value = "";
                                detalleUrgencia.disabled = true;
                            }
                        }
                    } else {
                        urgente.checked = false;
                        if (motivoUrgencia !== null) {
                            motivoUrgencia.value = "";
                            motivoUrgencia.disabled = true;
                        }
                        if (detalleUrgencia !== null) {
                            detalleUrgencia.value = "";
                            detalleUrgencia.disabled = true;
                        }
                    }

                    urgente.disabled = true;

                    if (valorUrgenciaOculto === null && urgente.form !== null) {
                        valorUrgenciaOculto = document.createElement("input");
                        valorUrgenciaOculto.type = "hidden";
                        valorUrgenciaOculto.id = "valorUrgenciaOculto";
                        valorUrgenciaOculto.name = urgente.name;
                        urgente.form.appendChild(valorUrgenciaOculto);
                    }

                    if (valorUrgenciaOculto !== null) {
                        if (urgente.checked) {
                            valorUrgenciaOculto.value = "true";
                        } else {
                            valorUrgenciaOculto.value = "false";
                        }
                    }
                } else {
                    urgente.disabled = false;
                    if (valorUrgenciaOculto !== null) {
                        valorUrgenciaOculto.remove();
                    }
                    if (motivoUrgencia !== null && detalleUrgencia !== null) {
                        if (urgente.checked) {
                            motivoUrgencia.disabled = false;
                            detalleUrgencia.disabled = false;
                        } else {
                            motivoUrgencia.disabled = true;
                            detalleUrgencia.disabled = true;
                            motivoUrgencia.value = "";
                            detalleUrgencia.value = "";
                        }
                    }
                }
                actualizarEstiloUrgencia();
            }

            if (fallecido.checked) {
                camposFallecimiento.classList.remove("d-none");
            } else {
                camposFallecimiento.classList.add("d-none");
                fechaFallecimiento.value = "";

                let fechaFallecimientoVisible = document.getElementById("fechaFallecimientoVisible");
                if (fechaFallecimientoVisible !== null) {
                    fechaFallecimientoVisible.value = "";
                    let eventoInput = new Event("input");
                    eventoInput.initEvent("input", true, false);
                    fechaFallecimientoVisible.dispatchEvent(new Event("input", {bubbles: true}));
                    fechaFallecimientoVisible.dispatchEvent(new Event("change", {bubbles: true}));
                    fechaFallecimientoVisible.removeAttribute("aria-invalid");
                    fechaFallecimientoVisible.classList.remove("campo-error");

                    let contenedorCalendario = fechaFallecimientoVisible.closest("[data-calendario]");
                    if (contenedorCalendario !== null && contenedorCalendario.parentElement !== null) {
                        let errorFormato = contenedorCalendario.parentElement.querySelector("#errorFormatoFecha");
                        if (errorFormato !== null) {
                            errorFormato.hidden = true;
                        }
                    }
                }

                let errorFechaFallecimiento = document.getElementById("errorFechaFallecimiento");
                if (errorFechaFallecimiento !== null) {
                    errorFechaFallecimiento.remove();
                }

                let leyendaFallecimiento = document.getElementById("fechaFallecimientoAyuda");
                if (leyendaFallecimiento !== null) {
                    if (leyendaFallecimiento.dataset.textoOriginal) {
                        leyendaFallecimiento.textContent = leyendaFallecimiento.dataset.textoOriginal;
                    }
                    leyendaFallecimiento.classList.remove("texto-acento");
                    leyendaFallecimiento.classList.add("texto-suave");
                    leyendaFallecimiento.hidden = false;
                }

                fechaFallecimientoEstimada.checked = false;
            }

            if (fechaFallecimiento.value !== "" && fallecido.checked) {
                fechaFallecimientoEstimada.disabled = false;
            } else {
                fechaFallecimientoEstimada.disabled = true;
                fechaFallecimientoEstimada.checked = false;
            }
        }

        fallecido.addEventListener("change", function () {
            actualizarCamposFallecimiento();
        });

        fechaFallecimiento.addEventListener("change", function () {
            if (fechaFallecimiento.value !== "" && fallecido.checked) {
                fechaFallecimientoEstimada.disabled = false;
            } else {
                fechaFallecimientoEstimada.disabled = true;
                fechaFallecimientoEstimada.checked = false;
            }
        });

        actualizarCamposFallecimiento();
    }

    let formulario = document.getElementById("formularioNuevoAnimal");
    let botonesGuardar = document.querySelectorAll("[data-guardar-animal]");

    if (formulario !== null && botonesGuardar.length > 0) {
        for (let botonGuardar of botonesGuardar) {
            botonGuardar.addEventListener("click", function () {
                formulario.requestSubmit();
            });
        }
    }

    function establecerHoraActualEnContenedor(contenedorTiempo) {
        if (contenedorTiempo === null) {
            return;
        }
        let selectHora = contenedorTiempo.querySelector("[data-tiempo-hora]");
        let selectMinuto = contenedorTiempo.querySelector("[data-tiempo-minuto]");
        let inputValor = contenedorTiempo.querySelector("[data-tiempo-valor]");

        if (selectHora === null || selectMinuto === null) {
            return;
        }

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

        if (inputValor !== null) {
            let h = selectHora.value || "00";
            let m = selectMinuto.value || "00";
            inputValor.value = h + ":" + m;
        }
    }

    function formatearFechaHoraActualLocalDateTime() {
        let ahora = new Date();
        let anio = ahora.getFullYear();
        let mes = String(ahora.getMonth() + 1).padStart(2, "0");
        let dia = String(ahora.getDate()).padStart(2, "0");
        let horas = String(ahora.getHours()).padStart(2, "0");
        let minutos = String(ahora.getMinutes()).padStart(2, "0");
        let segundos = String(ahora.getSeconds()).padStart(2, "0");
        return anio + "-" + mes + "-" + dia + "T" + horas + ":" + minutos + ":" + segundos;
    }

    let contenedoresTiempo = document.querySelectorAll("[data-tiempo]");
    for (let contenedorTiempo of contenedoresTiempo) {
        let selectHora = contenedorTiempo.querySelector("[data-tiempo-hora]");
        let selectMinuto = contenedorTiempo.querySelector("[data-tiempo-minuto]");
        let inputValor = contenedorTiempo.querySelector("[data-tiempo-valor]");

        if (selectHora !== null && selectMinuto !== null && inputValor !== null) {
            function sincronizarTiempo() {
                let h = selectHora.value || "00";
                let m = selectMinuto.value || "00";
                inputValor.value = h + ":" + m;
            }

            selectHora.addEventListener("change", sincronizarTiempo);
            selectMinuto.addEventListener("change", sincronizarTiempo);
            sincronizarTiempo();
        }
    }

    let switchMomentoActual = document.getElementById("momentoActualUbicacion");
    let modalCambiarUbicacion = document.getElementById("modalCambiarUbicacion");

    function actualizarEstadoControlesFechaHoraUbicacion() {
        let desactivar = switchMomentoActual !== null && switchMomentoActual.checked;

        let fechaVisible = document.getElementById("fechaInicioUbicacionVisible");
        let fechaValor = document.getElementById("fechaInicioUbicacionValor");
        let fechaBoton = document.getElementById("fechaInicioUbicacionBoton");
        let horaSelect = document.getElementById("horaInicioUbicacionHora");
        let minutoSelect = document.getElementById("horaInicioUbicacionMinuto");

        if (fechaVisible !== null) {
            fechaVisible.disabled = desactivar;
        }
        if (fechaValor !== null) {
            fechaValor.disabled = desactivar;
        }
        if (fechaBoton !== null) {
            fechaBoton.disabled = desactivar;
        }
        if (horaSelect !== null) {
            horaSelect.disabled = desactivar;
        }
        if (minutoSelect !== null) {
            minutoSelect.disabled = desactivar;
        }
    }

    if (switchMomentoActual !== null) {
        switchMomentoActual.addEventListener("change", function () {
            actualizarEstadoControlesFechaHoraUbicacion();
            if (!switchMomentoActual.checked && modalCambiarUbicacion !== null) {
                let contenedorTiempoModal = modalCambiarUbicacion.querySelector("[data-tiempo]");
                establecerHoraActualEnContenedor(contenedorTiempoModal);
            }
        });
        actualizarEstadoControlesFechaHoraUbicacion();
    }

    if (modalCambiarUbicacion !== null) {
        modalCambiarUbicacion.addEventListener("show.bs.modal", function () {
            let contenedorTiempoModal = modalCambiarUbicacion.querySelector("[data-tiempo]");
            establecerHoraActualEnContenedor(contenedorTiempoModal);
            actualizarEstadoControlesFechaHoraUbicacion();
        });
    }

    let formCambiarUbicacion = document.getElementById("formCambiarUbicacion");
    if (formCambiarUbicacion !== null) {
        formCambiarUbicacion.addEventListener("submit", function (evento) {
            let inputFechaHora = document.getElementById("fechaInicioLocalDateTime");
            if (inputFechaHora === null) {
                return;
            }

            if (switchMomentoActual !== null && switchMomentoActual.checked) {
                inputFechaHora.value = formatearFechaHoraActualLocalDateTime();
                return;
            }

            let inputFechaIso = document.getElementById("fechaInicioUbicacionValor");
            let inputHoraValor = document.getElementById("horaInicioUbicacionValor");

            if (inputFechaIso === null || inputHoraValor === null) {
                return;
            }

            let fecha = (inputFechaIso.value || "").trim();
            let hora = (inputHoraValor.value || "").trim();

            if (fecha === "" || hora === "") {
                evento.preventDefault();
                return;
            }

            let horaConSegundos = hora.length === 5 ? hora + ":00" : hora;
            inputFechaHora.value = fecha + "T" + horaConSegundos;
        });
    }
});