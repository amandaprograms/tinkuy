document.addEventListener("DOMContentLoaded", function () {
    const comun = window.ValidacionComun;
    let formularioPassword = document.getElementById("formularioCambiarPassword");
    let campoNuevaPassword = document.getElementById("nuevaPassword");
    let campoConfirmarPassword = document.getElementById("confirmarPassword");

    function obtenerOcrearError(campo, idError) {
        let contenedor = document.getElementById(idError);
        if (contenedor === null && campo !== null && campo.parentElement !== null) {
            contenedor = document.createElement("div");
            contenedor.id = idError;
            contenedor.classList.add("mensaje-error-campo", "mt-1");
            contenedor.setAttribute("aria-live", "polite");
            let padre = campo.parentElement;
            if (padre.classList.contains("position-relative")) {
                padre.insertAdjacentElement("afterend", contenedor);
            } else {
                padre.appendChild(contenedor);
            }
        }
        return contenedor;
    }

    function ocultarErroresServidor(campo, idErrorActivo) {
        if (campo !== null && campo.parentElement !== null) {
            let contenedorBase = campo.parentElement;
            if (contenedorBase.classList.contains("position-relative")) {
                contenedorBase = contenedorBase.parentElement;
            }
            if (contenedorBase !== null) {
                let errores = contenedorBase.querySelectorAll(".mensaje-error-campo");
                for (let i = 0; i < errores.length; i++) {
                    if (errores[i].id !== idErrorActivo) {
                        errores[i].textContent = "";
                        errores[i].classList.add("d-none");
                    }
                }
            }
        }
    }

    function mostrarError(campo, idError, mensaje) {
        if (campo !== null) {
            ocultarErroresServidor(campo, idError);
            campo.classList.add("campo-error");
            campo.setAttribute("aria-invalid", "true");
            let contenedor = obtenerOcrearError(campo, idError);
            if (contenedor !== null) {
                contenedor.textContent = mensaje;
                contenedor.classList.remove("d-none");
                contenedor.hidden = false;
            }
        }
    }

    function limpiarError(campo, idError) {
        if (campo !== null) {
            campo.classList.remove("campo-error");
            campo.removeAttribute("aria-invalid");
            ocultarErroresServidor(campo, idError);
        }
        let contenedor = document.getElementById(idError);
        if (contenedor !== null) {
            contenedor.textContent = "";
            contenedor.classList.add("d-none");
        }
    }

    function validarNuevaPassword() {
        if (campoNuevaPassword === null) return true;
        let valor = campoNuevaPassword.value ? campoNuevaPassword.value : "";
        if (valor.trim() === "") {
            mostrarError(campoNuevaPassword, "errorNuevaPassword", "La nueva contraseña es obligatoria");
            return false;
        }
        if (valor.length < 8 || valor.length > 100) {
            mostrarError(campoNuevaPassword, "errorNuevaPassword", "La contraseña debe tener entre 8 y 100 caracteres");
            return false;
        }
        limpiarError(campoNuevaPassword, "errorNuevaPassword");
        return true;
    }

    function validarConfirmarPassword() {
        if (campoConfirmarPassword === null) return true;
        let valorConfirmar = campoConfirmarPassword.value ? campoConfirmarPassword.value : "";
        let valorNueva = campoNuevaPassword !== null && campoNuevaPassword.value ? campoNuevaPassword.value : "";
        if (valorConfirmar.trim() === "") {
            mostrarError(campoConfirmarPassword, "errorConfirmarPassword", "Debes repetir la nueva contraseña");
            return false;
        }
        if (valorConfirmar.length < 8 || valorConfirmar.length > 100) {
            mostrarError(campoConfirmarPassword, "errorConfirmarPassword", "La contraseña debe tener entre 8 y 100 caracteres");
            return false;
        }
        if (valorConfirmar !== valorNueva) {
            mostrarError(campoConfirmarPassword, "errorConfirmarPassword", "Las contraseñas no coinciden");
            return false;
        }
        limpiarError(campoConfirmarPassword, "errorConfirmarPassword");
        return true;
    }

    if (campoNuevaPassword !== null) {
        campoNuevaPassword.addEventListener("input", function () {
            limpiarError(campoNuevaPassword, "errorNuevaPassword");
            if (campoConfirmarPassword !== null && campoConfirmarPassword.value !== "") {
                validarConfirmarPassword();
            }
        });
        campoNuevaPassword.addEventListener("blur", function () {
            validarNuevaPassword();
            if (campoConfirmarPassword !== null && campoConfirmarPassword.value !== "") {
                validarConfirmarPassword();
            }
        });
    }

    if (campoConfirmarPassword !== null) {
        campoConfirmarPassword.addEventListener("input", () => limpiarError(campoConfirmarPassword, "errorConfirmarPassword"));
        campoConfirmarPassword.addEventListener("blur", validarConfirmarPassword);
    }

    if (formularioPassword !== null) {
        formularioPassword.addEventListener("submit", function (evento) {
            let formularioValido = true;
            let primerCampoInvalido = null;

            if (!validarNuevaPassword()) {
                formularioValido = false;
                primerCampoInvalido = campoNuevaPassword;
            }

            if (!validarConfirmarPassword()) {
                formularioValido = false;
                if (primerCampoInvalido === null) {
                    primerCampoInvalido = campoConfirmarPassword;
                }
            }

            if (!formularioValido) {
                evento.preventDefault();
                if (primerCampoInvalido !== null) {
                    primerCampoInvalido.focus();
                }
            }
        });
    }
});
