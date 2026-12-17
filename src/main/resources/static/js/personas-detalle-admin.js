document.addEventListener("DOMContentLoaded", function () {
    let btnConfirmar = document.getElementById("confirmarBajaPersona");
    let formBaja = document.getElementById("formBajaPersona");
    if (btnConfirmar !== null && formBaja !== null) {
        btnConfirmar.addEventListener("click", function () {
            formBaja.submit();
        });
    }
});