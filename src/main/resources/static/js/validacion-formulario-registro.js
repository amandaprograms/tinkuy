document.addEventListener("DOMContentLoaded", function () {
    const comun = window.ValidacionComun;
    let formulario = document.getElementById("formularioRegistro");
    let campoNombre = document.getElementById("nombre");
    let campoApellido1 = document.getElementById("apellido1");
    let campoEmail = document.getElementById("email");
    let campoPrefijoPais = document.getElementById("prefijoPais");
    let campoTelefono = document.getElementById("telefono");
    let campoNombreUsuario = document.getElementById("nombreUsuario");
    let campoPassword = document.getElementById("password");
    let campoConfirmarPassword = document.getElementById("confirmarPassword");
    let campoConsentimientoRgpd = document.getElementById("consentimientoRgpd");

    const optsCampo = {saltarFormText: true};

    function validarNombre() {
        if (campoNombre === null) return true;
        let valor = comun.textoRecortado(campoNombre);
        if (valor === "") {
            comun.mostrarError(campoNombre, "errorNombre", "El nombre es obligatorio", optsCampo);
            return false;
        }
        comun.limpiarError(campoNombre, "errorNombre");
        return true;
    }

    function validarApellido1() {
        if (campoApellido1 === null) return true;
        let valor = comun.textoRecortado(campoApellido1);
        if (valor === "") {
            comun.mostrarError(campoApellido1, "errorApellido1", "El primer apellido es obligatorio", optsCampo);
            return false;
        }
        comun.limpiarError(campoApellido1, "errorApellido1");
        return true;
    }

    function validarEmail() {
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

    function validarTelefonoYPrefijo() {
        return comun.validarParejaTelefono(
            campoPrefijoPais,
            "errorPrefijoPais",
            campoTelefono,
            "errorTelefono",
            optsCampo
        );
    }

    function validarNombreUsuario() {
        if (campoNombreUsuario === null) return true;
        let valor = comun.textoRecortado(campoNombreUsuario);
        if (valor === "") {
            comun.mostrarError(campoNombreUsuario, "errorNombreUsuario", "El nombre de usuario es obligatorio", optsCampo);
            return false;
        }
        if (valor.length < 3) {
            comun.mostrarError(campoNombreUsuario, "errorNombreUsuario", "El nombre de usuario debe tener al menos 3 caracteres", optsCampo);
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

    function validarConfirmarPassword() {
        return comun.validarConfirmarPasswordCampo(
            campoConfirmarPassword,
            campoPassword,
            "errorConfirmarPassword",
            "Debes confirmar la contraseña",
            optsCampo
        );
    }

    function validarConsentimientoRgpd() {
        if (campoConsentimientoRgpd === null) return true;
        if (!campoConsentimientoRgpd.checked) {
            comun.mostrarError(campoConsentimientoRgpd, "errorConsentimientoRgpd", "Debes aceptar la política de privacidad (RGPD)", optsCampo);
            return false;
        }
        comun.limpiarError(campoConsentimientoRgpd, "errorConsentimientoRgpd");
        return true;
    }

    if (campoNombre !== null) {
        campoNombre.addEventListener("input", () => comun.limpiarError(campoNombre, "errorNombre"));
        campoNombre.addEventListener("blur", validarNombre);
    }

    if (campoApellido1 !== null) {
        campoApellido1.addEventListener("input", () => comun.limpiarError(campoApellido1, "errorApellido1"));
        campoApellido1.addEventListener("blur", validarApellido1);
    }

    if (campoEmail !== null) {
        campoEmail.addEventListener("input", () => comun.limpiarError(campoEmail, "errorEmail"));
        campoEmail.addEventListener("blur", validarEmail);
    }

    if (campoPrefijoPais !== null) {
        campoPrefijoPais.addEventListener("input", function () {
            comun.limpiarError(campoPrefijoPais, "errorPrefijoPais");
            let prefVal = comun.textoRecortado(campoPrefijoPais);
            let telVal = campoTelefono !== null ? comun.textoRecortado(campoTelefono) : "";
            if (telVal === "") {
                if (prefVal !== "") {
                    comun.mostrarError(campoTelefono, "errorTelefono", "Indicar el teléfono", optsCampo);
                } else {
                    comun.limpiarError(campoTelefono, "errorTelefono");
                }
            }
        });
        campoPrefijoPais.addEventListener("blur", validarTelefonoYPrefijo);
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
        campoTelefono.addEventListener("blur", validarTelefonoYPrefijo);
    }

    if (campoNombreUsuario !== null) {
        campoNombreUsuario.addEventListener("input", () => comun.limpiarError(campoNombreUsuario, "errorNombreUsuario"));
        campoNombreUsuario.addEventListener("blur", validarNombreUsuario);
    }

    if (campoPassword !== null) {
        campoPassword.addEventListener("input", function () {
            comun.limpiarError(campoPassword, "errorPassword");
            if (campoConfirmarPassword !== null && campoConfirmarPassword.value !== "") {
                validarConfirmarPassword();
            }
        });
        campoPassword.addEventListener("blur", function () {
            validarPassword();
            if (campoConfirmarPassword !== null && campoConfirmarPassword.value !== "") {
                validarConfirmarPassword();
            }
        });
    }

    if (campoConfirmarPassword !== null) {
        campoConfirmarPassword.addEventListener("input", () => comun.limpiarError(campoConfirmarPassword, "errorConfirmarPassword"));
        campoConfirmarPassword.addEventListener("blur", validarConfirmarPassword);
    }

    if (campoConsentimientoRgpd !== null) {
        campoConsentimientoRgpd.addEventListener("change", validarConsentimientoRgpd);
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

            if (!validarNombre()) registrarInvalido(campoNombre);
            if (!validarApellido1()) registrarInvalido(campoApellido1);
            if (!validarEmail()) registrarInvalido(campoEmail);
            if (!validarTelefonoYPrefijo()) {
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
            if (!validarNombreUsuario()) registrarInvalido(campoNombreUsuario);
            if (!validarPassword()) registrarInvalido(campoPassword);
            if (!validarConfirmarPassword()) registrarInvalido(campoConfirmarPassword);
            if (!validarConsentimientoRgpd()) registrarInvalido(campoConsentimientoRgpd);

            if (!formularioValido) {
                evento.preventDefault();
                if (primerCampoInvalido !== null) {
                    primerCampoInvalido.focus();
                }
            } else {
                comun.limpiarSoloDigitos(campoPrefijoPais);
                comun.limpiarSoloDigitos(campoTelefono);
            }
        });
    }
});