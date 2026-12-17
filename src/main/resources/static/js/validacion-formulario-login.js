document.addEventListener("DOMContentLoaded", function () {
    let form = document.getElementById("formLogin");
    let username = document.getElementById("username");
    let password = document.getElementById("password");
    let errorUsername = document.getElementById("errorUsername");
    let errorPassword = document.getElementById("errorPassword");
    let alertaCredenciales = document.getElementById("alertaCredenciales");

    function limpiarError(input, errorEl) {
        let grupo = input.closest(".input-group");
        if (grupo) {
            grupo.classList.remove("campo-invalido");
        }
        input.classList.remove("is-invalid");
        errorEl.textContent = "";
    }

    function marcarError(input, errorEl, mensaje) {
        let grupo = input.closest(".input-group");
        if (grupo) {
            grupo.classList.add("campo-invalido");
        }
        errorEl.textContent = mensaje;
    }

    if (username) {
        username.addEventListener("input", function () {
            limpiarError(username, errorUsername);
        });
    }

    if (password) {
        password.addEventListener("input", function () {
            limpiarError(password, errorPassword);
        });
    }

    if (form) {
        form.addEventListener("submit", function (event) {
            let valido = true;

            if (username.value.trim() === "") {
                marcarError(username, errorUsername, "Introduce tu nombre de usuario");
                valido = false;
            } else {
                limpiarError(username, errorUsername);
            }

            if (password.value.trim() === "") {
                marcarError(password, errorPassword, "Introduce tu contraseña");
                valido = false;
            } else {
                limpiarError(password, errorPassword);
            }

            if (valido === false) {
                event.preventDefault();
                if (alertaCredenciales) {
                    alertaCredenciales.remove();
                }
                let primerInvalido = form.querySelector(".campo-invalido input, .is-invalid");
                if (primerInvalido) {
                    primerInvalido.focus();
                }
            }
        });
    }
});