document.addEventListener("DOMContentLoaded", function () {
    let switchCrearPersona = document.getElementById("crearPersona");
    let camposPersona = document.getElementById("camposPersona");
    let campoNombre = document.getElementById("nombre");
    let campoApellido1 = document.getElementById("apellido1");
    let campoApellido2 = document.getElementById("apellido2");
    let campoEmail = document.getElementById("email");
    let campoPrefijoPais = document.getElementById("prefijoPais");
    let campoTelefono = document.getElementById("telefono");
    let switchConsentimientoRgpd = document.getElementById("consentimientoRgpd");

    function limpiarCamposPersona() {
        if (campoNombre !== null) {
            campoNombre.value = "";
        }
        if (campoApellido1 !== null) {
            campoApellido1.value = "";
        }
        if (campoApellido2 !== null) {
            campoApellido2.value = "";
        }
        if (campoEmail !== null) {
            campoEmail.value = "";
        }
        if (campoPrefijoPais !== null) {
            campoPrefijoPais.value = "";
        }
        if (campoTelefono !== null) {
            campoTelefono.value = "";
        }
        if (switchConsentimientoRgpd !== null) {
            switchConsentimientoRgpd.checked = false;
        }
    }

    function actualizarVisibilidadPersona() {
        if (switchCrearPersona !== null) {
            if (camposPersona !== null) {
                if (switchCrearPersona.checked) {
                    camposPersona.classList.remove("d-none");
                } else {
                    camposPersona.classList.add("d-none");
                    limpiarCamposPersona();
                }
            }
        }
    }

    if (switchCrearPersona !== null) {
        actualizarVisibilidadPersona();
        switchCrearPersona.addEventListener("change", function () {
            actualizarVisibilidadPersona();
        });
    }

    let botonesToggle = document.querySelectorAll("[data-toggle-password]");
    let indice = 0;

    function actualizarEstadoBoton(boton, campo, visible) {
        let iconoOculto = boton.querySelector("[data-icono-oculto]");
        let iconoVisible = boton.querySelector("[data-icono-visible]");
        if (visible) {
            campo.type = "text";
            boton.setAttribute("aria-pressed", "true");
            boton.setAttribute("aria-label", "Ocultar contraseña");
            if (iconoOculto !== null) {
                iconoOculto.classList.add("d-none");
            }
            if (iconoVisible !== null) {
                iconoVisible.classList.remove("d-none");
            }
        } else {
            campo.type = "password";
            boton.setAttribute("aria-pressed", "false");
            boton.setAttribute("aria-label", "Mostrar contraseña");
            if (iconoOculto !== null) {
                iconoOculto.classList.remove("d-none");
            }
            if (iconoVisible !== null) {
                iconoVisible.classList.add("d-none");
            }
        }
    }

    while (indice < botonesToggle.length) {
        let botonActual = botonesToggle[indice];
        botonActual.addEventListener("click", function () {
            let idCampo = botonActual.getAttribute("data-toggle-password");
            let campoObjetivo = document.getElementById(idCampo);
            if (campoObjetivo !== null) {
                if (campoObjetivo.type === "password") {
                    actualizarEstadoBoton(botonActual, campoObjetivo, true);
                } else {
                    actualizarEstadoBoton(botonActual, campoObjetivo, false);
                }
            }
        });
        indice = indice + 1;
    }

    let formularioBajaUsuario = document.getElementById("formBajaUsuario");
    let botonConfirmarBaja = document.getElementById("confirmarBajaUsuario");

    if (formularioBajaUsuario !== null && botonConfirmarBaja !== null) {
        botonConfirmarBaja.addEventListener("click", function () {
            formularioBajaUsuario.requestSubmit();
        });
    }
});