package com.protectora.tinkuy.exceptions;

import lombok.Getter;

@Getter
public class ValidacionException extends RuntimeException {

    private final String campo;

    public ValidacionException(String mensaje) {
        super(mensaje);
        this.campo = null;
    }

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }
}