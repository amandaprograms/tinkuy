document.addEventListener("DOMContentLoaded", function () {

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
            actualizarCamposUrgencia();
        });

        actualizarCamposUrgencia();
    }

    let fechaNacimiento = document.getElementById("fechaNacimiento");
    let fechaNacimientoEstimada = document.getElementById("fechaNacimientoEstimada");

    if (fechaNacimiento !== null && fechaNacimientoEstimada !== null) {

        function actualizarFechaNacimientoEstimada() {

            let hayFecha = fechaNacimiento.value !== "";

            if (hayFecha) {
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
});