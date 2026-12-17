document.addEventListener("DOMContentLoaded", function () {
    function crearFecha(anio, mes, dia) {
        let fecha = new Date(2000, 0, 1);
        fecha.setFullYear(anio, mes, dia);
        return fecha;
    }

    function obtenerFechaISO(fecha) {
        let anio = fecha.getFullYear();
        let mes = String(fecha.getMonth() + 1).padStart(2, "0");
        let dia = String(fecha.getDate()).padStart(2, "0");
        let resultado = anio + "-" + mes + "-" + dia;
        return resultado;
    }

    function obtenerFechaVisible(fecha) {
        let dia = String(fecha.getDate()).padStart(2, "0");
        let mes = String(fecha.getMonth() + 1).padStart(2, "0");
        let anio = fecha.getFullYear();
        let resultado = dia + "/" + mes + "/" + anio;
        return resultado;
    }

    function interpretarFechaISO(valor) {
        let coincidencia = valor.match(/^(\d{4})-(\d{2})-(\d{2})$/);
        let fecha = false;
        if (coincidencia) {
            let anio = Number(coincidencia[1]);
            let mes = Number(coincidencia[2]);
            let dia = Number(coincidencia[3]);
            let fechaConstruida = crearFecha(anio, mes - 1, dia);
            if (fechaConstruida.getFullYear() === anio && fechaConstruida.getMonth() === mes - 1 && fechaConstruida.getDate() === dia && anio > 0) {
                fechaConstruida.setHours(0, 0, 0, 0);
                fecha = fechaConstruida;
            }
        }
        return fecha;
    }

    function interpretarFechaVisible(valor) {
        let valorNormalizado = valor.replace(/-/g, "/");
        let coincidencia = valorNormalizado.match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
        let fecha = false;
        if (coincidencia) {
            let dia = Number(coincidencia[1]);
            let mes = Number(coincidencia[2]);
            let anio = Number(coincidencia[3]);
            let fechaConstruida = crearFecha(anio, mes - 1, dia);
            if (fechaConstruida.getFullYear() === anio && fechaConstruida.getMonth() === mes - 1 && fechaConstruida.getDate() === dia && anio > 0) {
                fechaConstruida.setHours(0, 0, 0, 0);
                fecha = fechaConstruida;
            }
        }
        return fecha;
    }

    function obtenerFechaLimite(valor) {
        let fecha = false;
        if (valor === "hoy") {
            fecha = new Date();
            fecha.setHours(0, 0, 0, 0);
        } else if (valor && valor !== "null") {
            fecha = interpretarFechaISO(valor);
        }
        return fecha;
    }

    function inicializarCalendario(contenedor) {
        let campoVisible = contenedor.querySelector("[data-calendario-campo]");
        let campoValor = contenedor.querySelector("[data-calendario-valor]");
        let botonCalendario = contenedor.querySelector("[data-calendario-boton]");
        let calendario = contenedor.querySelector(".calendario-fecha");
        let tituloMes = contenedor.querySelector("[data-calendario-mes]");
        let botonAnterior = contenedor.querySelector("[data-calendario-anterior]");
        let botonSiguiente = contenedor.querySelector("[data-calendario-siguiente]");
        let diasCalendario = contenedor.querySelector("[data-calendario-dias]");
        let elementoAperturaCalendario = null;

        if (campoVisible !== null && campoValor !== null && botonCalendario !== null && calendario !== null && tituloMes !== null && botonAnterior !== null && botonSiguiente !== null && diasCalendario !== null) {
            let hoy = new Date();
            hoy.setHours(0, 0, 0, 0);

            let fechaMinima = obtenerFechaLimite(campoValor.dataset.fechaMinima);
            let fechaMaxima = obtenerFechaLimite(campoValor.dataset.fechaMaxima);

            let fechaActiva = new Date(hoy);
            let mesMostrado = crearFecha(hoy.getFullYear(), hoy.getMonth(), 1);

            let formatoFecha = new Intl.DateTimeFormat("es-ES", {
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"
            });

            let formatoMes = new Intl.DateTimeFormat("es-ES", {
                month: "long",
                year: "numeric"
            });

            let leyendaAyuda = contenedor.nextElementSibling;
            if (leyendaAyuda !== null && !leyendaAyuda.classList.contains("leyenda-campo")) {
                leyendaAyuda = null;
            }

            if (leyendaAyuda !== null && !leyendaAyuda.dataset.textoOriginal) {
                leyendaAyuda.dataset.textoOriginal = leyendaAyuda.textContent.trim();
            }

            let mensajeFormatoIncorrecto = "Formato de fecha incorrecto. Utiliza dd/mm/aaaa.";
            let errorFormato = document.createElement("div");
            errorFormato.id = "errorFormatoFecha";
            errorFormato.className = "mensaje-error-campo mt-1 d-none";
            errorFormato.textContent = mensajeFormatoIncorrecto;
            errorFormato.hidden = true;

            if (leyendaAyuda !== null) {
                leyendaAyuda.insertAdjacentElement("afterend", errorFormato);
            } else {
                contenedor.insertAdjacentElement("afterend", errorFormato);
            }

            function validarEntradaParcial(valor) {
                let estado = "incompleta";
                let valorNormalizado = valor.replace(/-/g, "/");
                let partes = valorNormalizado.split("/");
                let coincidenciasSeparador = valorNormalizado.match(/\//g);
                let numeroSeparadores = 0;
                if (coincidenciasSeparador) {
                    numeroSeparadores = coincidenciasSeparador.length;
                }

                let estructuraValida = false;
                if (/^[0-9/]*$/.test(valorNormalizado) && numeroSeparadores <= 2 && partes.length <= 3) {
                    estructuraValida = true;
                }

                if (estructuraValida === false) {
                    estado = "incorrecta";
                } else if (valorNormalizado !== "") {
                    let diaTexto = partes[0];
                    let mesTexto = "";
                    let anioTexto = "";
                    if (partes.length > 1) {
                        mesTexto = partes[1];
                    }
                    if (partes.length > 2) {
                        anioTexto = partes[2];
                    }

                    let diaValido = true;
                    let mesValido = true;
                    let anioValido = true;

                    if (diaTexto.length === 0 || diaTexto.length > 2) {
                        diaValido = false;
                    } else if (diaTexto.length === 1) {
                        if (numeroSeparadores >= 1 && Number(diaTexto) === 0) {
                            diaValido = false;
                        }
                    } else {
                        let dia = Number(diaTexto);
                        if (dia < 1 || dia > 31) {
                            diaValido = false;
                        }
                    }

                    if (partes.length > 1) {
                        if (mesTexto.length > 2) {
                            mesValido = false;
                        } else if (mesTexto.length === 1) {
                            if (numeroSeparadores >= 2 && Number(mesTexto) === 0) {
                                mesValido = false;
                            }
                        } else if (mesTexto.length === 2) {
                            let mes = Number(mesTexto);
                            if (mes < 1 || mes > 12) {
                                mesValido = false;
                            }
                        }
                    }

                    if (partes.length > 2) {
                        if (anioTexto.length > 4) {
                            anioValido = false;
                        } else if (anioTexto.length === 4) {
                            let anio = Number(anioTexto);
                            if (anio < 1 || anio > 9999) {
                                anioValido = false;
                            }
                        }
                    }

                    if (numeroSeparadores >= 1 && diaTexto.length === 0) {
                        diaValido = false;
                    }

                    if (numeroSeparadores >= 2 && mesTexto.length === 0) {
                        mesValido = false;
                    }

                    if (diaValido && mesValido && partes.length > 1 && mesTexto.length > 0) {
                        let dia = Number(diaTexto);
                        let mes = Number(mesTexto);
                        if (mes >= 1 && mes <= 12) {
                            let maximoDias = 31;
                            if (mes === 4 || mes === 6 || mes === 9 || mes === 11) {
                                maximoDias = 30;
                            }
                            if (mes === 2) {
                                maximoDias = 29;
                            }
                            if (dia > maximoDias) {
                                diaValido = false;
                            }
                        }
                    }

                    if (diaValido === false || mesValido === false || anioValido === false) {
                        estado = "incorrecta";
                    } else if (numeroSeparadores === 2 && diaTexto.length > 0 && mesTexto.length > 0 && anioTexto.length === 4) {
                        let fecha = interpretarFechaVisible(valorNormalizado);
                        if (fecha) {
                            estado = "valida";
                        } else {
                            estado = "incorrecta";
                        }
                    } else {
                        estado = "incompleta";
                    }
                }
                return estado;
            }

            function fechaPermitida(fecha) {
                let permitida = true;
                if (fechaMinima && fecha < fechaMinima) {
                    permitida = false;
                }
                if (fechaMaxima && fecha > fechaMaxima) {
                    permitida = false;
                }
                return permitida;
            }

            function ajustarFecha(fecha) {
                let fechaAjustada = new Date(fecha);
                fechaAjustada.setHours(0, 0, 0, 0);
                if (fechaMinima && fechaAjustada < fechaMinima) {
                    fechaAjustada = new Date(fechaMinima);
                }
                if (fechaMaxima && fechaAjustada > fechaMaxima) {
                    fechaAjustada = new Date(fechaMaxima);
                }
                return fechaAjustada;
            }

            function obtenerMensajeFueraDeRango(fecha) {
                if (fechaMaxima && fecha > fechaMaxima) {
                    return "La fecha no puede ser posterior a hoy";
                }
                if (fechaMinima && fecha < fechaMinima) {
                    return "La fecha debe ser igual o posterior a hoy";
                }
                return mensajeFormatoIncorrecto;
            }

            function mostrarErrorFormato(mensajePersonalizado) {
                let textoError = mensajeFormatoIncorrecto;
                if (mensajePersonalizado) {
                    textoError = mensajePersonalizado;
                }
                errorFormato.textContent = textoError;
                errorFormato.hidden = false;
                if (leyendaAyuda !== null) {
                    if (!leyendaAyuda.dataset.textoOriginal) {
                        leyendaAyuda.dataset.textoOriginal = leyendaAyuda.textContent.trim();
                    }
                    leyendaAyuda.textContent = textoError;
                    leyendaAyuda.classList.remove("texto-suave");
                    leyendaAyuda.classList.add("texto-acento");
                    leyendaAyuda.hidden = false;
                }
                campoVisible.setAttribute("aria-invalid", "true");
            }

            function limpiarErrorFormato() {
                errorFormato.hidden = true;
                errorFormato.textContent = mensajeFormatoIncorrecto;
                let tieneOtroErrorVisible = false;
                if (contenedor.parentElement !== null) {
                    let erroresCampo = contenedor.parentElement.querySelectorAll(".mensaje-error-campo:not(#errorFormatoFecha)");
                    for (let errorCampo of erroresCampo) {
                        if (errorCampo.hidden === false && !errorCampo.classList.contains("d-none") && errorCampo.textContent.trim() !== "") {
                            tieneOtroErrorVisible = true;
                        }
                    }
                }
                if (leyendaAyuda !== null && tieneOtroErrorVisible === false) {
                    if (leyendaAyuda.dataset.textoOriginal) {
                        leyendaAyuda.textContent = leyendaAyuda.dataset.textoOriginal;
                    }
                    leyendaAyuda.classList.remove("texto-acento");
                    leyendaAyuda.classList.add("texto-suave");
                    leyendaAyuda.hidden = false;
                }
                if (tieneOtroErrorVisible === false) {
                    campoVisible.removeAttribute("aria-invalid");
                }
            }

            function esSeparadorFecha(caracter) {
                let esSeparador = false;
                if (caracter === "/" || caracter === "-") {
                    esSeparador = true;
                }
                return esSeparador;
            }

            function corregirSegmentosVacios() {
                let valor = campoVisible.value;
                if (valor.startsWith("/") || valor.startsWith("-") || /[/-]{2}/.test(valor)) {
                    campoVisible.value = "";
                    campoVisible.setSelectionRange(0, 0);
                }
            }

            function actualizarCampoDesdeTexto() {
                let valor = campoVisible.value.trim();
                let estado = validarEntradaParcial(valor);
                campoValor.value = "";
                if (valor === "") {
                    limpiarErrorFormato();
                } else if (estado === "incorrecta") {
                    mostrarErrorFormato();
                } else if (estado === "valida") {
                    let fecha = interpretarFechaVisible(valor);
                    if (fecha && fechaPermitida(fecha)) {
                        campoValor.value = obtenerFechaISO(fecha);
                        limpiarErrorFormato();
                    } else if (fecha) {
                        mostrarErrorFormato(obtenerMensajeFueraDeRango(fecha));
                    } else {
                        mostrarErrorFormato();
                    }
                } else {
                    limpiarErrorFormato();
                }
                campoValor.dispatchEvent(new Event("change", {bubbles: true}));
            }

            function gestionarBorrado(evento) {
                let tipoEntrada = "";
                if (evento.inputType) {
                    tipoEntrada = evento.inputType;
                }
                if (tipoEntrada.indexOf("delete") === 0) {
                    let inicio = campoVisible.selectionStart;
                    let fin = campoVisible.selectionEnd;
                    let valor = campoVisible.value;

                    if (inicio === fin) {
                        if (tipoEntrada === "deleteContentBackward" && inicio > 0 && esSeparadorFecha(valor.charAt(inicio - 1))) {
                            evento.preventDefault();
                            if (inicio > 1 && /\d/.test(valor.charAt(inicio - 2))) {
                                campoVisible.value = valor.substring(0, inicio - 2) + valor.substring(inicio - 1);
                                campoVisible.setSelectionRange(inicio - 2, inicio - 2);
                            }
                        } else if (tipoEntrada === "deleteContentForward" && inicio < valor.length && esSeparadorFecha(valor.charAt(inicio))) {
                            evento.preventDefault();
                            if (inicio + 1 < valor.length && /\d/.test(valor.charAt(inicio + 1))) {
                                campoVisible.value = valor.substring(0, inicio + 1) + valor.substring(inicio + 2);
                                campoVisible.setSelectionRange(inicio, inicio);
                            }
                        }
                    } else {
                        let valorNuevo = "";
                        let nuevaPosicion = 0;
                        evento.preventDefault();
                        for (let i = 0; i < valor.length; i++) {
                            let caracter = valor.charAt(i);
                            let seleccionado = false;
                            if (i >= inicio && i < fin) {
                                seleccionado = true;
                            }
                            if ((seleccionado && !esSeparadorFecha(caracter)) === false) {
                                valorNuevo = valorNuevo + caracter;
                                if (i < inicio) {
                                    nuevaPosicion = nuevaPosicion + 1;
                                }
                            }
                        }
                        campoVisible.value = valorNuevo;
                        campoVisible.setSelectionRange(nuevaPosicion, nuevaPosicion);
                    }
                    corregirSegmentosVacios();
                    actualizarCampoDesdeTexto();
                }
            }

            function aplicarSeparadorAutomatico(evento) {
                let valor = campoVisible.value;
                let posicion = campoVisible.selectionStart;
                let tipoEntrada = "";
                if (evento.inputType) {
                    tipoEntrada = evento.inputType;
                }
                if (tipoEntrada.indexOf("insertText") === 0 && posicion === valor.length) {
                    if (/^\d{2}$/.test(valor)) {
                        campoVisible.value = valor + "/";
                        campoVisible.setSelectionRange(3, 3);
                    } else if (/^\d{2}\/\d{2}$/.test(valor)) {
                        campoVisible.value = valor + "/";
                        campoVisible.setSelectionRange(6, 6);
                    }
                }
            }

            function normalizarFechaAlPerderFoco() {
                let valor = campoVisible.value.trim().replace(/-/g, "/");
                let estado = validarEntradaParcial(valor);
                if (estado === "valida") {
                    let fecha = interpretarFechaVisible(valor);
                    if (fecha && fechaPermitida(fecha)) {
                        campoVisible.value = obtenerFechaVisible(fecha);
                    }
                } else if (valor !== "") {
                    campoVisible.value = valor;
                }
                actualizarCampoDesdeTexto();
                if (valor !== "") {
                    let fechaEvaluada = interpretarFechaVisible(valor);
                    if (validarEntradaParcial(valor) === "incorrecta") {
                        mostrarErrorFormato();
                    } else if (fechaEvaluada && fechaPermitida(fechaEvaluada) === false) {
                        mostrarErrorFormato(obtenerMensajeFueraDeRango(fechaEvaluada));
                    }
                }
            }

            function actualizarMesMostrado() {
                mesMostrado = crearFecha(fechaActiva.getFullYear(), fechaActiva.getMonth(), 1);
                let textoMes = formatoMes.format(mesMostrado).toLowerCase();
                textoMes = textoMes.charAt(0).toUpperCase() + textoMes.slice(1);
                tituloMes.textContent = textoMes;

                let mesAnteriorFecha = crearFecha(mesMostrado.getFullYear(), mesMostrado.getMonth() - 1, 1);
                let mesSiguienteFecha = crearFecha(mesMostrado.getFullYear(), mesMostrado.getMonth() + 1, 1);
                let ultimoDiaMesAnterior = crearFecha(mesAnteriorFecha.getFullYear(), mesAnteriorFecha.getMonth() + 1, 0);
                let ultimoDiaMesSiguiente = crearFecha(mesSiguienteFecha.getFullYear(), mesSiguienteFecha.getMonth() + 1, 0);

                let anteriorBloqueado = false;
                if (fechaMinima && ultimoDiaMesAnterior < fechaMinima) {
                    anteriorBloqueado = true;
                }
                if (fechaMaxima && mesAnteriorFecha > fechaMaxima) {
                    anteriorBloqueado = true;
                }
                botonAnterior.disabled = anteriorBloqueado;

                let siguienteBloqueado = false;
                if (fechaMaxima && mesSiguienteFecha > fechaMaxima) {
                    siguienteBloqueado = true;
                }
                if (fechaMinima && ultimoDiaMesSiguiente < fechaMinima) {
                    siguienteBloqueado = true;
                }
                botonSiguiente.disabled = siguienteBloqueado;
            }

            function renderizarCalendario() {
                actualizarMesMostrado();
                diasCalendario.innerHTML = "";
                let primerDiaMes = crearFecha(mesMostrado.getFullYear(), mesMostrado.getMonth(), 1);
                let diaSemana = primerDiaMes.getDay();
                if (diaSemana === 0) {
                    diaSemana = 7;
                }
                let fechaInicio = crearFecha(mesMostrado.getFullYear(), mesMostrado.getMonth(), 1 - (diaSemana - 1));
                let botonRespaldo = null;
                let tieneBotonActivo = false;

                for (let semana = 0; semana < 6; semana++) {
                    let fila = document.createElement("tr");
                    for (let dia = 0; dia < 7; dia++) {
                        let fechaDia = new Date(fechaInicio);
                        fechaDia.setDate(fechaInicio.getDate() + (semana * 7) + dia);

                        let celda = document.createElement("td");
                        let botonDia = document.createElement("button");
                        botonDia.type = "button";
                        botonDia.className = "dia-calendario";
                        botonDia.textContent = fechaDia.getDate();

                        let fechaISO = obtenerFechaISO(fechaDia);
                        botonDia.dataset.fecha = fechaISO;
                        botonDia.setAttribute("aria-label", formatoFecha.format(fechaDia));

                        let esOtroMes = false;
                        if (fechaDia.getMonth() !== mesMostrado.getMonth()) {
                            esOtroMes = true;
                        }
                        let esFechaActiva = false;
                        if (fechaDia.getTime() === fechaActiva.getTime()) {
                            esFechaActiva = true;
                        }
                        let esFechaSeleccionada = false;
                        if (campoValor.value === fechaISO) {
                            esFechaSeleccionada = true;
                        }
                        let esHoy = false;
                        if (fechaDia.getTime() === hoy.getTime()) {
                            esHoy = true;
                        }

                        if (esOtroMes) {
                            botonDia.classList.add("dia-calendario-otro-mes");
                        }
                        if (fechaPermitida(fechaDia) === false) {
                            botonDia.disabled = true;
                        }
                        if (esOtroMes === false && botonDia.disabled === false && botonRespaldo === null) {
                            botonRespaldo = botonDia;
                        }
                        if (esFechaActiva && esOtroMes === false) {
                            botonDia.classList.add("dia-calendario-activo");
                            botonDia.tabIndex = 0;
                            tieneBotonActivo = true;
                        } else {
                            botonDia.tabIndex = -1;
                        }
                        if (esFechaSeleccionada) {
                            botonDia.classList.add("dia-calendario-seleccionado");
                        }
                        if (esHoy) {
                            botonDia.setAttribute("aria-current", "date");
                        }

                        botonDia.addEventListener("click", function () {
                            seleccionarFecha(fechaDia);
                        });

                        celda.appendChild(botonDia);
                        fila.appendChild(celda);
                    }
                    diasCalendario.appendChild(fila);
                }

                if (tieneBotonActivo === false && botonRespaldo !== null) {
                    botonRespaldo.classList.add("dia-calendario-activo");
                    botonRespaldo.tabIndex = 0;
                }
            }

            function enfocarFechaActiva() {
                let fechaISO = obtenerFechaISO(fechaActiva);
                let botonActivo = diasCalendario.querySelector('[data-fecha="' + fechaISO + '"]');
                if (botonActivo && botonActivo.disabled === false) {
                    botonActivo.focus();
                }
            }

            function actualizarDiaActivo() {
                let fechaISO = obtenerFechaISO(fechaActiva);
                let botonesDia = diasCalendario.querySelectorAll("[data-fecha]");
                for (let botonDia of botonesDia) {
                    botonDia.classList.remove("dia-calendario-activo");
                    if (botonDia.dataset.fecha === fechaISO) {
                        botonDia.classList.add("dia-calendario-activo");
                        botonDia.tabIndex = 0;
                    } else {
                        botonDia.tabIndex = -1;
                    }
                }
            }

            function mostrarCalendario(elemento) {
                elementoAperturaCalendario = elemento;
                let fechaGuardada = interpretarFechaISO(campoValor.value);
                if (fechaGuardada && fechaPermitida(fechaGuardada)) {
                    fechaActiva = new Date(fechaGuardada);
                } else {
                    fechaActiva = ajustarFecha(hoy);
                }
                mesMostrado = crearFecha(fechaActiva.getFullYear(), fechaActiva.getMonth(), 1);
                calendario.classList.remove("d-none");
                botonCalendario.setAttribute("aria-expanded", "true");
                renderizarCalendario();
                enfocarFechaActiva();
            }

            function cerrarCalendario(devolverFoco) {
                calendario.classList.add("d-none");
                botonCalendario.setAttribute("aria-expanded", "false");
                if (devolverFoco && elementoAperturaCalendario) {
                    elementoAperturaCalendario.focus();
                }
                elementoAperturaCalendario = null;
            }

            function seleccionarFecha(fecha) {
                if (fechaPermitida(fecha)) {
                    campoValor.value = obtenerFechaISO(fecha);
                    campoVisible.value = obtenerFechaVisible(fecha);
                    limpiarErrorFormato();
                    fechaActiva = new Date(fecha);
                    campoValor.dispatchEvent(new Event("change", {bubbles: true}));
                    cerrarCalendario(true);
                }
            }

            function cambiarFechaActiva(dias) {
                let mesAnterior = mesMostrado.getMonth();
                let anioAnterior = mesMostrado.getFullYear();
                let nuevaFecha = crearFecha(fechaActiva.getFullYear(), fechaActiva.getMonth(), fechaActiva.getDate() + dias);
                if (fechaMaxima && nuevaFecha > fechaMaxima) {
                    nuevaFecha = new Date(fechaMaxima);
                }
                if (fechaMinima && nuevaFecha < fechaMinima) {
                    nuevaFecha = new Date(fechaMinima);
                }
                fechaActiva = nuevaFecha;
                mesMostrado = crearFecha(fechaActiva.getFullYear(), fechaActiva.getMonth(), 1);
                if (mesMostrado.getMonth() !== mesAnterior || mesMostrado.getFullYear() !== anioAnterior) {
                    renderizarCalendario();
                } else {
                    actualizarDiaActivo();
                }
                enfocarFechaActiva();
            }

            function cambiarMes(cantidad, cambiarAnio) {
                let nuevoAnio = fechaActiva.getFullYear();
                let nuevoMes = fechaActiva.getMonth();
                if (cambiarAnio) {
                    nuevoAnio = nuevoAnio + cantidad;
                } else {
                    nuevoMes = nuevoMes + cantidad;
                }
                let ultimoDiaMes = crearFecha(nuevoAnio, nuevoMes + 1, 0).getDate();
                let nuevoDia = Math.min(fechaActiva.getDate(), ultimoDiaMes);
                let nuevaFecha = crearFecha(nuevoAnio, nuevoMes, nuevoDia);
                nuevaFecha = ajustarFecha(nuevaFecha);
                fechaActiva = nuevaFecha;
                mesMostrado = crearFecha(fechaActiva.getFullYear(), fechaActiva.getMonth(), 1);
                renderizarCalendario();
                enfocarFechaActiva();
            }

            botonCalendario.addEventListener("click", function () {
                if (calendario.classList.contains("d-none")) {
                    mostrarCalendario(botonCalendario);
                } else {
                    cerrarCalendario(false);
                }
            });

            campoVisible.addEventListener("keydown", function (evento) {
                if (evento.key === "Enter" || evento.key === " ") {
                    evento.preventDefault();
                    mostrarCalendario(campoVisible);
                }
            });

            campoVisible.addEventListener("beforeinput", function (evento) {
                if (evento.inputType && evento.inputType.indexOf("delete") === 0) {
                    gestionarBorrado(evento);
                } else if (evento.inputType && evento.inputType.indexOf("insert") === 0 && evento.data !== null) {
                    let inicio = campoVisible.selectionStart;
                    let fin = campoVisible.selectionEnd;
                    let valorActual = campoVisible.value;
                    let valorPropuesto = valorActual.substring(0, inicio) + evento.data + valorActual.substring(fin);
                    if (validarEntradaParcial(valorPropuesto) === "incorrecta") {
                        evento.preventDefault();
                    }
                }
            });

            campoVisible.addEventListener("input", function (evento) {
                corregirSegmentosVacios();
                aplicarSeparadorAutomatico(evento);
                actualizarCampoDesdeTexto();
            });

            campoVisible.addEventListener("change", function () {
                actualizarCampoDesdeTexto();
            });

            campoVisible.addEventListener("blur", function () {
                normalizarFechaAlPerderFoco();
            });

            campoVisible.addEventListener("paste", function (evento) {
                evento.preventDefault();
                let textoPegado = evento.clipboardData.getData("text");
                let inicio = campoVisible.selectionStart;
                let fin = campoVisible.selectionEnd;
                let valorActual = campoVisible.value;
                let valorNuevo = valorActual.substring(0, inicio) + textoPegado + valorActual.substring(fin);
                if (validarEntradaParcial(valorNuevo) !== "incorrecta") {
                    campoVisible.value = valorNuevo;
                    let nuevaPosicion = inicio + textoPegado.length;
                    campoVisible.setSelectionRange(nuevaPosicion, nuevaPosicion);
                    corregirSegmentosVacios();
                    actualizarCampoDesdeTexto();
                } else {
                    mostrarErrorFormato();
                }
            });

            botonAnterior.addEventListener("click", function () {
                cambiarMes(-1, false);
            });

            botonSiguiente.addEventListener("click", function () {
                cambiarMes(1, false);
            });

            diasCalendario.addEventListener("keydown", function (evento) {
                let tecla = evento.key;
                let movimientoRealizado = true;
                if (tecla === "ArrowLeft") {
                    cambiarFechaActiva(-1);
                } else if (tecla === "ArrowRight") {
                    cambiarFechaActiva(1);
                } else if (tecla === "ArrowUp") {
                    cambiarFechaActiva(-7);
                } else if (tecla === "ArrowDown") {
                    cambiarFechaActiva(7);
                } else if (tecla === "Home") {
                    let diaSemana = fechaActiva.getDay();
                    if (diaSemana === 0) {
                        diaSemana = 7;
                    }
                    cambiarFechaActiva(-(diaSemana - 1));
                } else if (tecla === "End") {
                    let diaSemana = fechaActiva.getDay();
                    if (diaSemana === 0) {
                        diaSemana = 7;
                    }
                    cambiarFechaActiva(7 - diaSemana);
                } else if (tecla === "PageUp") {
                    cambiarMes(-1, evento.shiftKey);
                } else if (tecla === "PageDown") {
                    cambiarMes(1, evento.shiftKey);
                } else if (tecla === "Escape") {
                    evento.preventDefault();
                    cerrarCalendario(true);
                } else if (tecla === "Enter" || tecla === " ") {
                    evento.preventDefault();
                    let fecha = interpretarFechaISO(evento.target.dataset.fecha || "");
                    if (fecha) {
                        seleccionarFecha(fecha);
                    }
                } else {
                    movimientoRealizado = false;
                }

                if (movimientoRealizado) {
                    evento.preventDefault();
                }
            });

            calendario.addEventListener("keydown", function (evento) {
                if (evento.key === "Escape") {
                    evento.preventDefault();
                    cerrarCalendario(true);
                }
            });

            document.addEventListener("click", function (evento) {
                let clicDentroDelCalendario = contenedor.contains(evento.target);
                let calendarioAbierto = !calendario.classList.contains("d-none");
                if (calendarioAbierto && clicDentroDelCalendario === false) {
                    cerrarCalendario(false);
                }
            });

            let fechaInicial = interpretarFechaISO(campoValor.value);
            if (fechaInicial && fechaPermitida(fechaInicial)) {
                campoVisible.value = obtenerFechaVisible(fechaInicial);
            } else {
                campoValor.value = "";
                campoVisible.value = "";
            }

            actualizarCampoDesdeTexto();
        }
    }

    let calendarios = document.querySelectorAll("[data-calendario]");
    for (let contenedor of calendarios) {
        inicializarCalendario(contenedor);
    }
});