document.addEventListener("DOMContentLoaded", function () {

    function sincronizarEstadoTarjetaDesactivada(tarjeta, excluirIds) {
        if (tarjeta === null) {
            return;
        }

        let excluidos = excluirIds || [];
        let estaDesactivada = tarjeta.classList.contains("tarjeta-desactivada");
        let controles = tarjeta.querySelectorAll("input, select, textarea, button");

        for (let i = 0; i < controles.length; i++) {
            let control = controles[i];

            if (excluidos.indexOf(control.id) !== -1) {
                continue;
            }

            if (estaDesactivada) {
                if (control.dataset.deshabilitadoPrevio === undefined) {
                    control.dataset.deshabilitadoPrevio = control.disabled ? "true" : "false";
                }
                control.disabled = true;
            } else {
                if (control.dataset.deshabilitadoPrevio !== undefined) {
                    control.disabled = control.dataset.deshabilitadoPrevio === "true";
                    delete control.dataset.deshabilitadoPrevio;
                } else {
                    control.disabled = false;
                }
            }
        }
    }

    let especieSelect = document.getElementById("especie");
    let razaSelect = document.getElementById("raza");

    if (especieSelect !== null && razaSelect !== null) {

        let elementosRaza = razaSelect.querySelectorAll("option[data-especie-id]");
        let opcionesRaza = [];

        for (let i = 0; i < elementosRaza.length; i++) {
            opcionesRaza.push(elementosRaza[i]);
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

                for (let i = 0; i < opcionesRaza.length; i++) {
                    let opcion = opcionesRaza[i];

                    if (opcion.dataset.especieId === especieId) {
                        razaSelect.appendChild(opcion);
                    }
                }

                if (mantenerSeleccion && razaSeleccionada !== "") {

                    let razaExiste = false;

                    for (let i = 0; i < razaSelect.options.length; i++) {
                        let opcionActual = razaSelect.options[i];

                        if (opcionActual.value === razaSeleccionada) {
                            razaExiste = true;
                        }
                    }

                    if (razaExiste) {
                        razaSelect.value = razaSeleccionada;
                    } else {
                        razaSelect.value = "";
                    }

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
        urgenteInicial = urgente.checked;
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

            let urgenciaActiva = urgente.checked;

            if (urgenciaActiva) {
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

            let existeFecha = fechaNacimiento.value !== "";

            if (existeFecha) {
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

    if (fallecido !== null &&
        camposFallecimiento !== null &&
        fechaFallecimiento !== null &&
        fechaFallecimientoEstimada !== null) {

        function actualizarCamposFallecimiento() {

            let animalFallecido = fallecido.checked;

            if (tarjetaUrgencia !== null) {
                if (animalFallecido) {
                    tarjetaUrgencia.classList.add("animal-fallecido");
                } else {
                    tarjetaUrgencia.classList.remove("animal-fallecido");
                }
            }

            if (urgente !== null) {

                let valorUrgenciaOculto = document.getElementById("valorUrgenciaOculto");

                if (animalFallecido) {

                    if (urgenteInicial) {

                        let urgenciaCambiada = false;

                        if (urgenciaModificada ||
                            !urgente.checked ||
                            motivoUrgencia.value !== motivoUrgenciaInicial ||
                            detalleUrgencia.value !== detalleUrgenciaInicial) {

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

                    actualizarCamposUrgencia();
                }

                actualizarEstiloUrgencia();
            }

            if (animalFallecido) {
                camposFallecimiento.classList.remove("d-none");
            } else {
                camposFallecimiento.classList.add("d-none");

                fechaFallecimiento.value = "";

                let fechaFallecimientoVisible = document.getElementById("fechaFallecimientoVisible");

                if (fechaFallecimientoVisible !== null) {
                    fechaFallecimientoVisible.value = "";

                    let eventoInput = new Event("input", {
                        bubbles: true
                    });

                    fechaFallecimientoVisible.dispatchEvent(eventoInput);

                    let eventoChange = new Event("change", {
                        bubbles: true
                    });

                    fechaFallecimientoVisible.dispatchEvent(eventoChange);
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

            actualizarFechaFallecimientoEstimada();
        }

        function actualizarFechaFallecimientoEstimada() {

            let existeFecha = fechaFallecimiento.value !== "";

            if (existeFecha && fallecido.checked) {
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
            actualizarFechaFallecimientoEstimada();
        });

        actualizarCamposFallecimiento();
    }

    let formulario = document.getElementById("formularioNuevoAnimal");
    let botonesGuardar = document.querySelectorAll("[data-guardar-animal]");

    if (formulario !== null && botonesGuardar.length > 0) {

        for (let i = 0; i < botonesGuardar.length; i++) {

            botonesGuardar[i].addEventListener("click", function () {
                formulario.requestSubmit();
            });
        }
    }
});