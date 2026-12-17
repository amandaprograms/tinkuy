window.ValidacionComun = (function () {
    function textoRecortado(campo) {
        let resultado = "";
        if (campo && campo.value) {
            resultado = campo.value.trim();
        }
        return resultado;
    }

    function soloDigitos(texto) {
        let valido = false;
        if (texto && texto.length > 0) {
            valido = true;
            for (let caracter of texto) {
                if (caracter < "0" || caracter > "9") {
                    valido = false;
                }
            }
        }
        return valido;
    }

    function limpiarSoloDigitos(campo) {
        if (campo) {
            let actual = "";
            if (campo.value) {
                actual = campo.value.trim();
            }
            let limpio = "";
            for (let caracter of actual) {
                if (caracter >= "0" && caracter <= "9") {
                    limpio = limpio + caracter;
                }
            }
            if (campo.value !== limpio) {
                campo.value = limpio;
            }
        }
    }

    function esEmailValido(email) {
        let limpio = email.trim();
        let arroba = limpio.indexOf("@");
        let punto = limpio.indexOf(".", arroba);
        let valido = false;
        if (arroba > 0 && punto > arroba + 1 && punto < limpio.length - 1) {
            valido = true;
        }
        return valido;
    }

    function obtenerContenedorReferencia(campo) {
        let referencia = campo;
        if (campo && campo.parentElement) {
            let padre = campo.parentElement;
            if (padre.classList.contains("input-group") || padre.classList.contains("position-relative")) {
                referencia = padre;
            }
        }
        return referencia;
    }

    function obtenerOcrearContenedorError(campo, idError, opciones) {
        let opts = {};
        if (opciones) {
            opts = opciones;
        }
        let contenedor = document.getElementById(idError);
        if (contenedor === null && campo) {
            contenedor = document.createElement("div");
            contenedor.id = idError;
            contenedor.classList.add("mensaje-error-campo", "mt-1");
            contenedor.setAttribute("aria-live", "polite");

            if (campo.type === "checkbox" && campo.parentElement && campo.parentElement.classList.contains("form-check")) {
                campo.parentElement.insertAdjacentElement("afterend", contenedor);
            } else {
                let referencia = obtenerContenedorReferencia(campo);
                let siguiente = referencia.nextElementSibling;
                if (opts.saltarFormText && siguiente && siguiente.classList.contains("form-text")) {
                    siguiente.insertAdjacentElement("afterend", contenedor);
                } else {
                    referencia.insertAdjacentElement("afterend", contenedor);
                }
            }
        }
        return contenedor;
    }

    function ocultarErroresHermanos(campo, idErrorActivo) {
        if (campo && campo.parentElement) {
            let base = campo.parentElement;
            if (base.classList.contains("input-group") || base.classList.contains("position-relative")) {
                base = base.parentElement;
            }
            if (base) {
                let errores = base.querySelectorAll(".mensaje-error-campo");
                for (let el of errores) {
                    if (el.id !== idErrorActivo) {
                        el.textContent = "";
                        el.classList.add("d-none");
                        el.hidden = true;
                    }
                }
            }
        }
    }

    function mostrarError(campo, idError, mensaje, opciones) {
        if (campo) {
            ocultarErroresHermanos(campo, idError);
            campo.classList.add("campo-error");
            campo.setAttribute("aria-invalid", "true");
            let contenedor = obtenerOcrearContenedorError(campo, idError, opciones);
            if (contenedor) {
                contenedor.textContent = mensaje;
                contenedor.classList.remove("d-none");
                contenedor.hidden = false;
            }
        }
    }

    function limpiarError(campo, idError) {
        if (campo) {
            campo.classList.remove("campo-error");
            campo.removeAttribute("aria-invalid");
        }
        let contenedor = document.getElementById(idError);
        if (contenedor) {
            contenedor.textContent = "";
            contenedor.classList.add("d-none");
            contenedor.hidden = true;
        }
    }

    function validarPasswordCampo(campo, idError, mensajeObligatorio, opciones) {
        let valido = true;
        if (campo) {
            let valor = "";
            if (campo.value) {
                valor = campo.value;
            }
            if (valor.trim() === "") {
                mostrarError(campo, idError, mensajeObligatorio, opciones);
                valido = false;
            } else if (valor.length < 8 || valor.length > 100) {
                mostrarError(campo, idError, "La contraseña debe tener entre 8 y 100 caracteres", opciones);
                valido = false;
            } else {
                limpiarError(campo, idError);
            }
        }
        return valido;
    }

    function validarConfirmarPasswordCampo(campoConfirmar, campoOriginal, idError, mensajeObligatorio, opciones) {
        let valido = true;
        if (campoConfirmar) {
            let valorConfirmar = "";
            if (campoConfirmar.value) {
                valorConfirmar = campoConfirmar.value;
            }
            let valorOriginal = "";
            if (campoOriginal && campoOriginal.value) {
                valorOriginal = campoOriginal.value;
            }
            if (valorConfirmar.trim() === "") {
                mostrarError(campoConfirmar, idError, mensajeObligatorio, opciones);
                valido = false;
            } else if (valorConfirmar.length < 8 || valorConfirmar.length > 100) {
                mostrarError(campoConfirmar, idError, "La contraseña debe tener entre 8 y 100 caracteres", opciones);
                valido = false;
            } else if (valorConfirmar !== valorOriginal) {
                mostrarError(campoConfirmar, idError, "Las contraseñas no coinciden", opciones);
                valido = false;
            } else {
                limpiarError(campoConfirmar, idError);
            }
        }
        return valido;
    }

    function validarParejaTelefono(campoPrefijo, idErrorPrefijo, campoTelefono, idErrorTelefono, opciones) {
        let prefijoOk = true;
        let telefonoOk = true;

        if (campoPrefijo) {
            limpiarSoloDigitos(campoPrefijo);
        }
        if (campoTelefono) {
            limpiarSoloDigitos(campoTelefono);
        }

        let pref = textoRecortado(campoPrefijo);
        let tel = textoRecortado(campoTelefono);

        if (pref === "" && tel === "") {
            limpiarError(campoPrefijo, idErrorPrefijo);
            limpiarError(campoTelefono, idErrorTelefono);
        } else {
            if (pref === "") {
                mostrarError(campoPrefijo, idErrorPrefijo, "Introduce el prefijo", opciones);
                prefijoOk = false;
            } else if (soloDigitos(pref) === false || pref.length < 1 || pref.length > 4) {
                mostrarError(campoPrefijo, idErrorPrefijo, "Introduce un prefijo válido", opciones);
                prefijoOk = false;
            } else {
                limpiarError(campoPrefijo, idErrorPrefijo);
            }

            if (tel === "") {
                mostrarError(campoTelefono, idErrorTelefono, "Indica el teléfono", opciones);
                telefonoOk = false;
            } else {
                let minimo = 6;
                if (pref === "34") {
                    minimo = 9;
                }
                if (soloDigitos(tel) === false || tel.length < minimo || tel.length > 15) {
                    mostrarError(campoTelefono, idErrorTelefono, "Introduce un teléfono numérico válido (mínimo " + minimo + " dígitos)", opciones);
                    telefonoOk = false;
                } else {
                    limpiarError(campoTelefono, idErrorTelefono);
                }
            }
        }

        let todoOk = false;
        if (prefijoOk && telefonoOk) {
            todoOk = true;
        }
        return todoOk;
    }

    return {
        textoRecortado: textoRecortado,
        soloDigitos: soloDigitos,
        limpiarSoloDigitos: limpiarSoloDigitos,
        esEmailValido: esEmailValido,
        mostrarError: mostrarError,
        limpiarError: limpiarError,
        validarPasswordCampo: validarPasswordCampo,
        validarConfirmarPasswordCampo: validarConfirmarPasswordCampo,
        validarParejaTelefono: validarParejaTelefono
    };
})();