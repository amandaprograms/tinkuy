let LETRAS_CONTROL_DOC = "TRWAGMYFPDXBNJZSQVHLCKE";

function normalizarDocumento(valor) {
    let resultado = "";
    if (valor && typeof valor === "string") {
        resultado = valor.trim().toUpperCase().replace(/[\s-]/g, "");
    }
    return resultado;
}

function normalizarNumeroNie(valor) {
    let normalizado = "";
    if (valor.startsWith("X")) {
        normalizado = "0" + valor.slice(1);
    } else if (valor.startsWith("Y")) {
        normalizado = "1" + valor.slice(1);
    } else if (valor.startsWith("Z")) {
        normalizado = "2" + valor.slice(1);
    }
    return normalizado;
}

function calcularLetraDocumentoEs(valor) {
    let limpio = normalizarDocumento(valor);
    let letra = "";

    if (/^\d{8}[A-Z]?$/.test(limpio)) {
        let numeroDni = Number.parseInt(limpio.slice(0, 8), 10);
        letra = LETRAS_CONTROL_DOC[numeroDni % 23];
    } else if (/^[XYZ]\d{7}[A-Z]?$/.test(limpio)) {
        let baseNumerica = normalizarNumeroNie(limpio.slice(0, 8));
        if (baseNumerica !== "") {
            let numeroNie = Number.parseInt(baseNumerica, 10);
            letra = LETRAS_CONTROL_DOC[numeroNie % 23];
        }
    }

    return letra;
}

function esDniONieValido(valor, tipoDocumento) {
    let limpio = normalizarDocumento(valor);
    let tipo = "";
    if (tipoDocumento) {
        tipo = tipoDocumento.trim().toUpperCase();
    }

    let esDni = false;
    if (/^\d{8}[A-Z]$/.test(limpio)) {
        esDni = true;
    }

    let esNie = false;
    if (/^[XYZ]\d{7}[A-Z]$/.test(limpio)) {
        esNie = true;
    }

    let formatoValido = true;
    if (tipo === "DNI" && esDni === false) {
        formatoValido = false;
    }
    if (tipo === "NIE" && esNie === false) {
        formatoValido = false;
    }
    if (tipo === "" && esDni === false && esNie === false) {
        formatoValido = false;
    }

    let valido = false;
    if (formatoValido) {
        let letraEsperada = calcularLetraDocumentoEs(limpio);
        let letraIntroducida = limpio.slice(-1);
        if (letraEsperada !== "" && letraIntroducida === letraEsperada) {
            valido = true;
        }
    }

    return valido;
}