package com.protectora.tinkuy.exceptions;

public class AlmacenamientoArchivoException extends RuntimeException {

    public AlmacenamientoArchivoException(String mensaje) {

        super(mensaje);
    }

    public AlmacenamientoArchivoException(String mensaje, Throwable causa) {

        super(mensaje, causa);
    }

}