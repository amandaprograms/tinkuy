function crearFecha(anio, mes, dia) {
    return new Date(anio, mes, dia);
}

function obtenerFechaISO(fecha) {
    let anio = fecha.getFullYear();
    let mes = String(fecha.getMonth() + 1).padStart(2, "0");
    let dia = String(fecha.getDate()).padStart(2, "0");

    return anio + "-" + mes + "-" + dia;
}

function obtenerFechaVisible(fecha) {
    let dia = String(fecha.getDate()).padStart(2, "0");
    let mes = String(fecha.getMonth() + 1).padStart(2, "0");
    let anio = fecha.getFullYear();

    return dia + "/" + mes + "/" + anio;
}

function interpretarFechaISO(valor) {
    let coincidencia = valor.match(/^(\d{4})-(\d{2})-(\d{2})$/);

    if (!coincidencia) {
        return null;
    }

    let anio = Number(coincidencia[1]);
    let mes = Number(coincidencia[2]);
    let dia = Number(coincidencia[3]);

    let fecha = crearFecha(anio, mes - 1, dia);

    if (
        fecha.getFullYear() !== anio ||
        fecha.getMonth() !== mes - 1 ||
        fecha.getDate() !== dia
    ) {
        return null;
    }

    fecha.setHours(0, 0, 0, 0);

    return fecha;
}

function interpretarFechaVisible(valor) {
    let coincidencia = valor.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);

    if (!coincidencia) {
        return null;
    }

    let dia = Number(coincidencia[1]);
    let mes = Number(coincidencia[2]);
    let anio = Number(coincidencia[3]);

    let fecha = crearFecha(anio, mes - 1, dia);

    if (
        fecha.getFullYear() !== anio ||
        fecha.getMonth() !== mes - 1 ||
        fecha.getDate() !== dia
    ) {
        return null;
    }

    fecha.setHours(0, 0, 0, 0);

    return fecha;
}

function obtenerFechaLimite(valor) {
    if (!valor || valor === "null") {
        return null;
    }

    if (valor === "hoy") {
        let hoy = new Date();
        hoy.setHours(0, 0, 0, 0);

        return hoy;
    }

    return interpretarFechaISO(valor);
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

    if (
        !campoVisible ||
        !campoValor ||
        !botonCalendario ||
        !calendario ||
        !tituloMes ||
        !botonAnterior ||
        !botonSiguiente ||
        !diasCalendario
    ) {
        return false;
    }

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

    let textoMes = formatoMes.format(mesMostrado).toLowerCase();

    textoMes = textoMes.charAt(0).toUpperCase() + textoMes.slice(1);

    tituloMes.textContent = textoMes;

    function fechaPermitida(fecha) {
        if (fechaMinima && fecha < fechaMinima) {
            return false;
        }

        if (fechaMaxima && fecha > fechaMaxima) {
            return false;
        }

        return true;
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

    function actualizarCampoDesdeTexto() {
        let valor = campoVisible.value.trim();

        if (valor === "") {
            campoValor.value = "";
            campoVisible.setCustomValidity("");
            campoVisible.removeAttribute("aria-invalid");

            campoValor.dispatchEvent(new Event("change", {
                bubbles: true
            }));

            return false;
        }

        let fecha = interpretarFechaVisible(valor);

        if (fecha && fechaPermitida(fecha)) {
            campoValor.value = obtenerFechaISO(fecha);
            campoVisible.setCustomValidity("");
            campoVisible.removeAttribute("aria-invalid");
        } else {
            campoValor.value = "";

            campoVisible.setCustomValidity("");

            campoVisible.setAttribute("aria-invalid", "true");
        }

        campoValor.dispatchEvent(new Event("change", {
            bubbles: true
        }));
    }

    function actualizarMesMostrado() {
        mesMostrado = crearFecha(
            fechaActiva.getFullYear(),
            fechaActiva.getMonth(),
            1
        );

        tituloMes.textContent = formatoMes.format(mesMostrado);

        let mesAnteriorFecha = crearFecha(
            mesMostrado.getFullYear(),
            mesMostrado.getMonth() - 1,
            1
        );

        let mesSiguienteFecha = crearFecha(
            mesMostrado.getFullYear(),
            mesMostrado.getMonth() + 1,
            1
        );

        let ultimoDiaMesAnterior = crearFecha(
            mesAnteriorFecha.getFullYear(),
            mesAnteriorFecha.getMonth() + 1,
            0
        );

        let ultimoDiaMesSiguiente = crearFecha(
            mesSiguienteFecha.getFullYear(),
            mesSiguienteFecha.getMonth() + 1,
            0
        );

        botonAnterior.disabled =
            (fechaMinima && ultimoDiaMesAnterior < fechaMinima) ||
            (fechaMaxima && mesAnteriorFecha > fechaMaxima);

        botonSiguiente.disabled =
            (fechaMaxima && mesSiguienteFecha > fechaMaxima) ||
            (fechaMinima && ultimoDiaMesSiguiente < fechaMinima);
    }

    function renderizarCalendario() {
        actualizarMesMostrado();
        diasCalendario.innerHTML = "";

        let primerDiaMes = crearFecha(
            mesMostrado.getFullYear(),
            mesMostrado.getMonth(),
            1
        );

        let diaSemana = primerDiaMes.getDay();

        if (diaSemana === 0) {
            diaSemana = 7;
        }

        let fechaInicio = crearFecha(
            mesMostrado.getFullYear(),
            mesMostrado.getMonth(),
            1 - (diaSemana - 1)
        );

        let botonRespaldo = null;
        let tieneBotonActivo = false;

        for (let semana = 0; semana < 6; semana++) {
            let fila = document.createElement("tr");

            for (let dia = 0; dia < 7; dia++) {
                let fechaDia = new Date(fechaInicio);

                fechaDia.setDate(
                    fechaInicio.getDate() + (semana * 7) + dia
                );

                let celda = document.createElement("td");
                let botonDia = document.createElement("button");

                botonDia.type = "button";
                botonDia.className = "dia-calendario";
                botonDia.textContent = fechaDia.getDate();

                let fechaISO = obtenerFechaISO(fechaDia);

                botonDia.dataset.fecha = fechaISO;

                botonDia.setAttribute(
                    "aria-label",
                    formatoFecha.format(fechaDia)
                );

                let esOtroMes =
                    fechaDia.getMonth() !== mesMostrado.getMonth();

                let esFechaActiva =
                    fechaDia.getTime() === fechaActiva.getTime();

                let esFechaSeleccionada =
                    campoValor.value === fechaISO;

                let esHoy =
                    fechaDia.getTime() === hoy.getTime();

                if (esOtroMes) {
                    botonDia.classList.add("dia-calendario-otro-mes");
                }

                if (!fechaPermitida(fechaDia)) {
                    botonDia.disabled = true;
                }

                if (!esOtroMes && !botonDia.disabled && !botonRespaldo) {
                    botonRespaldo = botonDia;
                }

                if (esFechaActiva && !esOtroMes) {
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

        if (!tieneBotonActivo && botonRespaldo) {
            botonRespaldo.classList.add("dia-calendario-activo");
            botonRespaldo.tabIndex = 0;
        }
    }

    function enfocarFechaActiva() {
        let fechaISO = obtenerFechaISO(fechaActiva);

        let botonActivo = diasCalendario.querySelector(
            '[data-fecha="' + fechaISO + '"]'
        );

        if (botonActivo && !botonActivo.disabled) {
            botonActivo.focus();
        }
    }

    function actualizarDiaActivo() {
        let fechaISO = obtenerFechaISO(fechaActiva);
        let botonesDia = diasCalendario.querySelectorAll("[data-fecha]");

        botonesDia.forEach(function (botonDia) {
            let esFechaActiva = botonDia.dataset.fecha === fechaISO;

            botonDia.classList.remove("dia-calendario-activo");

            if (esFechaActiva) {
                botonDia.classList.add("dia-calendario-activo");
                botonDia.tabIndex = 0;
            } else {
                botonDia.tabIndex = -1;
            }
        });
    }

    function mostrarCalendario(elemento) {
        elementoAperturaCalendario = elemento;

        let fechaGuardada = interpretarFechaISO(campoValor.value);

        if (fechaGuardada && fechaPermitida(fechaGuardada)) {
            fechaActiva = new Date(fechaGuardada);
        } else {
            fechaActiva = ajustarFecha(hoy);
        }

        mesMostrado = crearFecha(
            fechaActiva.getFullYear(),
            fechaActiva.getMonth(),
            1
        );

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
        if (!fechaPermitida(fecha)) {
            return false;
        }

        campoValor.value = obtenerFechaISO(fecha);
        campoVisible.value = obtenerFechaVisible(fecha);

        campoVisible.setCustomValidity("");
        campoVisible.removeAttribute("aria-invalid");

        fechaActiva = new Date(fecha);

        campoValor.dispatchEvent(new Event("change", {
            bubbles: true
        }));

        cerrarCalendario(true);
    }

    function cambiarFechaActiva(dias) {
        let mesAnterior = mesMostrado.getMonth();
        let anioAnterior = mesMostrado.getFullYear();

        let nuevaFecha = crearFecha(
            fechaActiva.getFullYear(),
            fechaActiva.getMonth(),
            fechaActiva.getDate() + dias
        );

        if (fechaMaxima && nuevaFecha > fechaMaxima) {
            nuevaFecha = new Date(fechaMaxima);
        }

        if (fechaMinima && nuevaFecha < fechaMinima) {
            nuevaFecha = new Date(fechaMinima);
        }

        fechaActiva = nuevaFecha;

        mesMostrado = crearFecha(
            fechaActiva.getFullYear(),
            fechaActiva.getMonth(),
            1
        );

        let haCambiadoElMes =
            mesMostrado.getMonth() !== mesAnterior ||
            mesMostrado.getFullYear() !== anioAnterior;

        if (haCambiadoElMes) {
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
            nuevoAnio += cantidad;
        } else {
            nuevoMes += cantidad;
        }

        let ultimoDiaMes = crearFecha(
            nuevoAnio,
            nuevoMes + 1,
            0
        ).getDate();

        let nuevoDia = Math.min(
            fechaActiva.getDate(),
            ultimoDiaMes
        );

        let nuevaFecha = crearFecha(
            nuevoAnio,
            nuevoMes,
            nuevoDia
        );

        nuevaFecha = ajustarFecha(nuevaFecha);
        fechaActiva = nuevaFecha;

        mesMostrado = crearFecha(
            fechaActiva.getFullYear(),
            fechaActiva.getMonth(),
            1
        );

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

    campoVisible.addEventListener("input", function () {
        let valor = campoVisible.value;
        let valorFiltrado = valor.replace(/[^0-9/]/g, "");

        if (valor !== valorFiltrado) {
            campoVisible.value = valorFiltrado;
        }

        actualizarCampoDesdeTexto();
    });

    campoVisible.addEventListener("change", function () {
        actualizarCampoDesdeTexto();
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

            let fecha = interpretarFechaISO(
                evento.target.dataset.fecha || ""
            );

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

        if (calendarioAbierto && !clicDentroDelCalendario) {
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

    campoVisible.setCustomValidity("");
    campoVisible.removeAttribute("aria-invalid");
}

document.addEventListener("DOMContentLoaded", function () {
    let calendarios = document.querySelectorAll("[data-calendario]");

    calendarios.forEach(function (contenedor) {
        inicializarCalendario(contenedor);
    });
});