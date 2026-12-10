document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('formLogin');
    const username = document.getElementById('username');
    const password = document.getElementById('password');
    const errorUsername = document.getElementById('errorUsername');
    const errorPassword = document.getElementById('errorPassword');
    const alertaCredenciales = document.getElementById('alertaCredenciales');

    function limpiarError(input, errorEl) {
        const grupo = input.closest('.input-group');
        if (grupo) {
            grupo.classList.remove('campo-invalido');
        }
        input.classList.remove('is-invalid');
        errorEl.textContent = '';
    }

    function marcarError(input, errorEl, mensaje) {
        const grupo = input.closest('.input-group');
        if (grupo) {
            grupo.classList.add('campo-invalido');
        }
        errorEl.textContent = mensaje;
    }

    username.addEventListener('input', () => limpiarError(username, errorUsername));
    password.addEventListener('input', () => limpiarError(password, errorPassword));

    form.addEventListener('submit', (event) => {
        let valido = true;

        if (!username.value.trim()) {
            marcarError(username, errorUsername, 'Introduce tu nombre de usuario');
            valido = false;
        } else {
            limpiarError(username, errorUsername);
        }

        if (!password.value.trim()) {
            marcarError(password, errorPassword, 'Introduce tu contraseña');
            valido = false;
        } else {
            limpiarError(password, errorPassword);
        }

        if (!valido) {
            event.preventDefault();
            if (alertaCredenciales) {
                alertaCredenciales.remove();
            }
            const primerInvalido = form.querySelector('.campo-invalido input, .is-invalid');
            if (primerInvalido) {
                primerInvalido.focus();
            }
        }
    });
});