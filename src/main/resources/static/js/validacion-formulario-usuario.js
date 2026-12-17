document.addEventListener("DOMContentLoaded", function () {
    let comun = window.ValidacionComun;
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

    let optsCampo = {saltarFormText: false};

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
        let activa = false;
        if (switchCrearPersona !== null && switchCrearPersona.checked) {
            activa = true;
        }
        return activa;
    }

    function limpiarErroresPersona() {
        comun.limpiarError(campoNombre, "errorNombre");
        comun.limpiarError(campoApellido1, "errorApellido1");
        comun.limpiarError(campoEmail, "errorEmail");
        comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
        comun.limpiarError(campoTelefono, "errorTelefono");
    }

    function actualizarVisibilidadPersona() {
        if (personaActiva()) {
            if (seccionCamposPersona !== null) {
                seccionCamposPersona.classList.remove("d-none");
            }
        } else {
            if (seccionCamposPersona !== null) {
                seccionCamposPersona.classList.add("d-none");
            }
            limpiarErroresPersona();
        }
    }

    function validarNombreUsuario() {
        let valido = true;
        if (campoNombreUsuario !== null) {
            let valor = comun.textoRecortado(campoNombreUsuario);
            if (valor === "") {
                comun.mostrarError(campoNombreUsuario, "errorNombreUsuario", "El nombre de usuario es obligatorio", optsCampo);
                valido = false;
            } else {
                comun.limpiarError(campoNombreUsuario, "errorNombreUsuario");
            }
        }
        return valido;
    }

    function validarPassword() {
        let resultado = comun.validarPasswordCampo(
            campoPassword,
            "errorPassword",
            "La contraseña es obligatoria",
            optsCampo
        );
        return resultado;
    }

    function validarRepetirPassword() {
        let resultado = comun.validarConfirmarPasswordCampo(
            campoRepetirPassword,
            campoPassword,
            "errorRepetirPassword",
            "Debes repetir la contraseña",
            optsCampo
        );
        return resultado;
    }

    function validarRoles() {
        let checkboxes = document.querySelectorAll("input[name='rolIds']");
        let marcado = false;
        for (let checkbox of checkboxes) {
            if (checkbox.checked) {
                marcado = true;
            }
        }
        if (marcado) {
            limpiarErrorRoles();
        } else {
            mostrarErrorRoles("Selecciona al menos un rol");
        }
        return marcado;
    }

    function validarNombrePersona() {
        let valido = true;
        if (personaActiva() === false) {
            comun.limpiarError(campoNombre, "errorNombre");
        } else if (campoNombre !== null) {
            let valor = comun.textoRecortado(campoNombre);
            if (valor === "") {
                comun.mostrarError(campoNombre, "errorNombre", "El nombre es obligatorio", optsCampo);
                valido = false;
            } else {
                comun.limpiarError(campoNombre, "errorNombre");
            }
        }
        return valido;
    }

    function validarApellido1Persona() {
        let valido = true;
        if (personaActiva() === false) {
            comun.limpiarError(campoApellido1, "errorApellido1");
        } else if (campoApellido1 !== null) {
            let valor = comun.textoRecortado(campoApellido1);
            if (valor === "") {
                comun.mostrarError(campoApellido1, "errorApellido1", "El primer apellido es obligatorio", optsCampo);
                valido = false;
            } else {
                comun.limpiarError(campoApellido1, "errorApellido1");
            }
        }
        return valido;
    }

    function validarEmailPersona() {
        let valido = true;
        if (personaActiva() === false) {
            comun.limpiarError(campoEmail, "errorEmail");
        } else if (campoEmail !== null) {
            let valor = comun.textoRecortado(campoEmail);
            if (valor === "") {
                comun.mostrarError(campoEmail, "errorEmail", "El correo electrónico es obligatorio", optsCampo);
                valido = false;
            } else if (comun.esEmailValido(valor) === false) {
                comun.mostrarError(campoEmail, "errorEmail", "Introduce un correo electrónico válido", optsCampo);
                valido = false;
            } else {
                comun.limpiarError(campoEmail, "errorEmail");
            }
        }
        return valido;
    }

    function validarTelefonoYPrefijoPersona() {
        let valido = true;
        if (personaActiva() === false) {
            comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
            comun.limpiarError(campoTelefono, "errorTelefono");
        } else {
            valido = comun.validarParejaTelefono(
                campoPrefijoPais,
                "errorPrefijoPais",
                campoTelefono,
                "errorTelefono",
                optsCampo
            );
        }
        return valido;
    }

    actualizarVisibilidadPersona();

    if (switchCrearPersona !== null) {
        switchCrearPersona.addEventListener("change", actualizarVisibilidadPersona);
    }

    if (campoNombreUsuario !== null) {
        campoNombreUsuario.addEventListener("input", function () {
            comun.limpiarError(campoNombreUsuario, "errorNombreUsuario");
        });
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
        campoRepetirPassword.addEventListener("input", function () {
            comun.limpiarError(campoRepetirPassword, "errorRepetirPassword");
        });
        campoRepetirPassword.addEventListener("blur", validarRepetirPassword);
    }

    let checkboxesRoles = document.querySelectorAll("input[name='rolIds']");
    for (let checkboxRol of checkboxesRoles) {
        checkboxRol.addEventListener("change", validarRoles);
    }

    if (campoNombre !== null) {
        campoNombre.addEventListener("input", function () {
            comun.limpiarError(campoNombre, "errorNombre");
        });
        campoNombre.addEventListener("blur", validarNombrePersona);
    }

    if (campoApellido1 !== null) {
        campoApellido1.addEventListener("input", function () {
            comun.limpiarError(campoApellido1, "errorApellido1");
        });
        campoApellido1.addEventListener("blur", validarApellido1Persona);
    }

    if (campoEmail !== null) {
        campoEmail.addEventListener("input", function () {
            comun.limpiarError(campoEmail, "errorEmail");
        });
        campoEmail.addEventListener("blur", validarEmailPersona);
    }

    if (campoPrefijoPais !== null) {
        campoPrefijoPais.addEventListener("input", function () {
            comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
            let prefVal = comun.textoRecortado(campoPrefijoPais);
            let telVal = "";
            if (campoTelefono !== null) {
                telVal = comun.textoRecortado(campoTelefono);
            }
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
            let prefVal = "";
            if (campoPrefijoPais !== null) {
                prefVal = comun.textoRecortado(campoPrefijoPais);
            }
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

            if (validarNombreUsuario() === false) {
                registrarInvalido(campoNombreUsuario);
            }
            if (validarPassword() === false) {
                registrarInvalido(campoPassword);
            }
            if (validarRepetirPassword() === false) {
                registrarInvalido(campoRepetirPassword);
            }
            if (validarRoles() === false) {
                registrarInvalido(document.querySelector("input[name='rolIds']"));
            }
            if (validarNombrePersona() === false) {
                registrarInvalido(campoNombre);
            }
            if (validarApellido1Persona() === false) {
                registrarInvalido(campoApellido1);
            }
            if (validarEmailPersona() === false) {
                registrarInvalido(campoEmail);
            }
            if (validarTelefonoYPrefijoPersona() === false) {
                let pref = comun.textoRecortado(campoPrefijoPais);
                let tel = comun.textoRecortado(campoTelefono);
                if (pref !== "" && comun.soloDigitos(pref) === false) {
                    registrarInvalido(campoPrefijoPais);
                } else if (tel !== "" && comun.soloDigitos(tel) === false) {
                    registrarInvalido(campoTelefono);
                } else if (pref === "" && tel !== "") {
                    registrarInvalido(campoPrefijoPais);
                } else {
                    registrarInvalido(campoTelefono);
                }
            }

            if (formularioValido === false) {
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