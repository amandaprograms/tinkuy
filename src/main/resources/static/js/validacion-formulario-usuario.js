document.addEventListener("DOMContentLoaded", function () {
    const comun = window.ValidacionComun;
    let formulario = document.getElementById("formularioNuevoUsuario");
    let switchCrearPersona = document.getElementById("crearPersona");
    let seccionCamposPersona = document.getElementById("camposPersona");
    let campoNombreUsuario = document.getElementById("nombreUsuario");
    let campoPassword = document.getElementById("password");
    let campoRepetirPassword = document.getElementById("repetirPassword");
    let campoNombre = document.getElementById("nombre");
    let campoApellido1 = document.getElementById("apellido1");
    let campoEmail = document.getElementById("email");
    let campoPrefijoPais = document.getElementById("prefijoPais");
    let campoTelefono = document.getElementById("telefono");

    const optsCampo = {saltarFormText: false};

    function obtenerContenedorRoles() {
        let contenedor = document.getElementById("errorRolIds");
        if (contenedor === null) {
            let primerRol = document.querySelector("input[name='rolIds']");
            if (primerRol !== null) {
                let listaRoles = primerRol.closest(".d-flex.flex-column");
                if (listaRoles !== null) {
                    contenedor = document.createElement("div");
                    contenedor.id = "errorRolIds";
                    contenedor.classList.add("mensaje-error-campo", "mt-1");
                    contenedor.setAttribute("aria-live", "polite");
                    listaRoles.appendChild(contenedor);
                }
            }
        }
        return contenedor;
    }

    function limpiarErrorRoles() {
        let contenedor = obtenerContenedorRoles();
        if (contenedor !== null) {
            contenedor.textContent = "";
            contenedor.classList.add("d-none");
            contenedor.hidden = true;
        }
    }

    function mostrarErrorRoles(mensaje) {
        let contenedor = obtenerContenedorRoles();
        if (contenedor !== null) {
            contenedor.textContent = mensaje;
            contenedor.classList.remove("d-none");
            contenedor.hidden = false;
        }
    }

    function personaActiva() {
        return switchCrearPersona !== null && switchCrearPersona.checked;
    }

    function actualizarVisibilidadPersona() {
        let activa = personaActiva();
        if (seccionCamposPersona !== null) {
            seccionCamposPersona.classList.toggle("d-none", !activa);
        }
        if (!activa) {
            limpiarErroresPersona();
        }
    }

    function limpiarErroresPersona() {
        comun.limpiarError(campoNombre, "errorNombre");
        comun.limpiarError(campoApellido1, "errorApellido1");
        comun.limpiarError(campoEmail, "errorEmail");
        comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
        comun.limpiarError(campoTelefono, "errorTelefono");
    }

    function validarNombreUsuario() {
        if (campoNombreUsuario === null) return true;
        let valor = comun.textoRecortado(campoNombreUsuario);
        if (valor === "") {
            comun.mostrarError(campoNombreUsuario, "errorNombreUsuario", "El nombre de usuario es obligatorio", optsCampo);
            return false;
        }
        comun.limpiarError(campoNombreUsuario, "errorNombreUsuario");
        return true;
    }

    function validarPassword() {
        return comun.validarPasswordCampo(
            campoPassword,
            "errorPassword",
            "La contraseña es obligatoria",
            optsCampo
        );
    }

    function validarRepetirPassword() {
        return comun.validarConfirmarPasswordCampo(
            campoRepetirPassword,
            campoPassword,
            "errorRepetirPassword",
            "Debes repetir la contraseña",
            optsCampo
        );
    }

    function validarRoles() {
        let checkboxes = document.querySelectorAll("input[name='rolIds']");
        let marcado = false;
        for (let i = 0; i < checkboxes.length; i++) {
            if (checkboxes[i].checked) {
                marcado = true;
            }
        }
        if (marcado) {
            limpiarErrorRoles();
            return true;
        }
        mostrarErrorRoles("Selecciona al menos un rol");
        return false;
    }

    function validarNombrePersona() {
        if (!personaActiva()) {
            comun.limpiarError(campoNombre, "errorNombre");
            return true;
        }
        if (campoNombre === null) return true;
        let valor = comun.textoRecortado(campoNombre);
        if (valor === "") {
            comun.mostrarError(campoNombre, "errorNombre", "El nombre es obligatorio", optsCampo);
            return false;
        }
        comun.limpiarError(campoNombre, "errorNombre");
        return true;
    }

    function validarApellido1Persona() {
        if (!personaActiva()) {
            comun.limpiarError(campoApellido1, "errorApellido1");
            return true;
        }
        if (campoApellido1 === null) return true;
        let valor = comun.textoRecortado(campoApellido1);
        if (valor === "") {
            comun.mostrarError(campoApellido1, "errorApellido1", "El primer apellido es obligatorio", optsCampo);
            return false;
        }
        comun.limpiarError(campoApellido1, "errorApellido1");
        return true;
    }

    function validarEmailPersona() {
        if (!personaActiva()) {
            comun.limpiarError(campoEmail, "errorEmail");
            return true;
        }
        if (campoEmail === null) return true;
        let valor = comun.textoRecortado(campoEmail);
        if (valor === "") {
            comun.mostrarError(campoEmail, "errorEmail", "El correo electrónico es obligatorio", optsCampo);
            return false;
        }
        if (!comun.esEmailValido(valor)) {
            comun.mostrarError(campoEmail, "errorEmail", "Introduce un correo electrónico válido", optsCampo);
            return false;
        }
        comun.limpiarError(campoEmail, "errorEmail");
        return true;
    }

    function validarTelefonoYPrefijoPersona() {
        if (!personaActiva()) {
            comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
            comun.limpiarError(campoTelefono, "errorTelefono");
            return true;
        }
        return comun.validarParejaTelefono(
            campoPrefijoPais,
            "errorPrefijoPais",
            campoTelefono,
            "errorTelefono",
            optsCampo
        );
    }

    actualizarVisibilidadPersona();

    if (switchCrearPersona !== null) {
        switchCrearPersona.addEventListener("change", actualizarVisibilidadPersona);
    }

    if (campoNombreUsuario !== null) {
        campoNombreUsuario.addEventListener("input", () => comun.limpiarError(campoNombreUsuario, "errorNombreUsuario"));
        campoNombreUsuario.addEventListener("blur", validarNombreUsuario);
    }

    if (campoPassword !== null) {
        campoPassword.addEventListener("input", function () {
            comun.limpiarError(campoPassword, "errorPassword");
            if (campoRepetirPassword !== null && campoRepetirPassword.value !== "") {
                validarRepetirPassword();
            }
        });
        campoPassword.addEventListener("blur", function () {
            validarPassword();
            if (campoRepetirPassword !== null && campoRepetirPassword.value !== "") {
                validarRepetirPassword();
            }
        });
    }

    if (campoRepetirPassword !== null) {
        campoRepetirPassword.addEventListener("input", () => comun.limpiarError(campoRepetirPassword, "errorRepetirPassword"));
        campoRepetirPassword.addEventListener("blur", validarRepetirPassword);
    }

    let checkboxesRoles = document.querySelectorAll("input[name='rolIds']");
    for (let i = 0; i < checkboxesRoles.length; i++) {
        checkboxesRoles[i].addEventListener("change", validarRoles);
    }

    if (campoNombre !== null) {
        campoNombre.addEventListener("input", () => comun.limpiarError(campoNombre, "errorNombre"));
        campoNombre.addEventListener("blur", validarNombrePersona);
    }

    if (campoApellido1 !== null) {
        campoApellido1.addEventListener("input", () => comun.limpiarError(campoApellido1, "errorApellido1"));
        campoApellido1.addEventListener("blur", validarApellido1Persona);
    }

    if (campoEmail !== null) {
        campoEmail.addEventListener("input", () => comun.limpiarError(campoEmail, "errorEmail"));
        campoEmail.addEventListener("blur", validarEmailPersona);
    }

    if (campoPrefijoPais !== null) {
        campoPrefijoPais.addEventListener("input", function () {
            comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
            let prefVal = comun.textoRecortado(campoPrefijoPais);
            let telVal = campoTelefono !== null ? comun.textoRecortado(campoTelefono) : "";
            if (telVal === "") {
                if (prefVal !== "") {
                    comun.mostrarError(campoTelefono, "errorTelefono", "Indica el teléfono", optsCampo);
                } else {
                    comun.limpiarError(campoTelefono, "errorTelefono");
                }
            }
        });
        campoPrefijoPais.addEventListener("blur", validarTelefonoYPrefijoPersona);
    }

    if (campoTelefono !== null) {
        campoTelefono.addEventListener("input", function () {
            comun.limpiarError(campoTelefono, "errorTelefono");
            let telVal = comun.textoRecortado(campoTelefono);
            let prefVal = campoPrefijoPais !== null ? comun.textoRecortado(campoPrefijoPais) : "";
            if (prefVal === "") {
                if (telVal !== "") {
                    comun.mostrarError(campoPrefijoPais, "errorPrefijoPais", "Introduce el prefijo", optsCampo);
                } else {
                    comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
                }
            }
        });
        campoTelefono.addEventListener("blur", validarTelefonoYPrefijoPersona);
    }

    if (formulario !== null) {
        formulario.addEventListener("submit", function (evento) {
            let formularioValido = true;
            let primerCampoInvalido = null;

            function registrarInvalido(campo) {
                formularioValido = false;
                if (primerCampoInvalido === null && campo !== null) {
                    primerCampoInvalido = campo;
                }
            }

            if (!validarNombreUsuario()) registrarInvalido(campoNombreUsuario);
            if (!validarPassword()) registrarInvalido(campoPassword);
            if (!validarRepetirPassword()) registrarInvalido(campoRepetirPassword);
            if (!validarRoles()) {
                registrarInvalido(document.querySelector("input[name='rolIds']"));
            }
            if (!validarNombrePersona()) registrarInvalido(campoNombre);
            if (!validarApellido1Persona()) registrarInvalido(campoApellido1);
            if (!validarEmailPersona()) registrarInvalido(campoEmail);
            if (!validarTelefonoYPrefijoPersona()) {
                let pref = comun.textoRecortado(campoPrefijoPais);
                let tel = comun.textoRecortado(campoTelefono);
                if (pref !== "" && !comun.soloDigitos(pref)) {
                    registrarInvalido(campoPrefijoPais);
                } else if (tel !== "" && !comun.soloDigitos(tel)) {
                    registrarInvalido(campoTelefono);
                } else if (pref === "" && tel !== "") {
                    registrarInvalido(campoPrefijoPais);
                } else {
                    registrarInvalido(campoTelefono);
                }
            }

            if (!formularioValido) {
                evento.preventDefault();
                if (primerCampoInvalido !== null) {
                    primerCampoInvalido.focus();
                }
            } else if (personaActiva()) {
                comun.limpiarSoloDigitos(campoPrefijoPais);
                comun.limpiarSoloDigitos(campoTelefono);
            }
        });
    }
});