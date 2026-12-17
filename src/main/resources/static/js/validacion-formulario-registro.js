document.addEventListener("DOMContentLoaded", function () {
    let comun = window.ValidacionComun;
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

    let optsCampo = {saltarFormText: true};

    function validarNombre() {
        let valido = true;
        if (campoNombre !== null) {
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

    function validarApellido1() {
        let valido = true;
        if (campoApellido1 !== null) {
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

    function validarEmail() {
        let valido = true;
        if (campoEmail !== null) {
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

    function validarTelefonoYPrefijo() {
        let resultado = comun.validarParejaTelefono(
            campoPrefijoPais,
            "errorPrefijoPais",
            campoTelefono,
            "errorTelefono",
            optsCampo
        );
        return resultado;
    }

    function validarNombreUsuario() {
        let valido = true;
        if (campoNombreUsuario !== null) {
            let valor = comun.textoRecortado(campoNombreUsuario);
            if (valor === "") {
                comun.mostrarError(campoNombreUsuario, "errorNombreUsuario", "El nombre de usuario es obligatorio", optsCampo);
                valido = false;
            } else if (valor.length < 3) {
                comun.mostrarError(campoNombreUsuario, "errorNombreUsuario", "El nombre de usuario debe tener al menos 3 caracteres", optsCampo);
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

    function validarConfirmarPassword() {
        let resultado = comun.validarConfirmarPasswordCampo(
            campoConfirmarPassword,
            campoPassword,
            "errorConfirmarPassword",
            "Debes confirmar la contraseña",
            optsCampo
        );
        return resultado;
    }

    function validarConsentimientoRgpd() {
        let valido = true;
        if (campoConsentimientoRgpd !== null) {
            if (campoConsentimientoRgpd.checked === false) {
                comun.mostrarError(campoConsentimientoRgpd, "errorConsentimientoRgpd", "Debes aceptar la política de privacidad (RGPD)", optsCampo);
                valido = false;
            } else {
                comun.limpiarError(campoConsentimientoRgpd, "errorConsentimientoRgpd");
            }
        }
        return valido;
    }

    if (campoNombre !== null) {
        campoNombre.addEventListener("input", function () {
            comun.limpiarError(campoNombre, "errorNombre");
        });
        campoNombre.addEventListener("blur", validarNombre);
    }

    if (campoApellido1 !== null) {
        campoApellido1.addEventListener("input", function () {
            comun.limpiarError(campoApellido1, "errorApellido1");
        });
        campoApellido1.addEventListener("blur", validarApellido1);
    }

    if (campoEmail !== null) {
        campoEmail.addEventListener("input", function () {
            comun.limpiarError(campoEmail, "errorEmail");
        });
        campoEmail.addEventListener("blur", validarEmail);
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
        campoTelefono.addEventListener("blur", validarTelefonoYPrefijo);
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
        campoConfirmarPassword.addEventListener("input", function () {
            comun.limpiarError(campoConfirmarPassword, "errorConfirmarPassword");
        });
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

            if (validarNombre() === false) {
                registrarInvalido(campoNombre);
            }
            if (validarApellido1() === false) {
                registrarInvalido(campoApellido1);
            }
            if (validarEmail() === false) {
                registrarInvalido(campoEmail);
            }
            if (validarTelefonoYPrefijo() === false) {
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
            if (validarNombreUsuario() === false) {
                registrarInvalido(campoNombreUsuario);
            }
            if (validarPassword() === false) {
                registrarInvalido(campoPassword);
            }
            if (validarConfirmarPassword() === false) {
                registrarInvalido(campoConfirmarPassword);
            }
            if (validarConsentimientoRgpd() === false) {
                registrarInvalido(campoConsentimientoRgpd);
            }

            if (formularioValido === false) {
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