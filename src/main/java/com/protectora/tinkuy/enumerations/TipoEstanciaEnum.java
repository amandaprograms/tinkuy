package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoEstanciaEnum {

    PROTECTORA("Protectora"),
    ACOGIDA("Acogida"),
    ADOPCION("Hogar"),
    OTRO("Otra ubicación");

    private final String etiqueta;
}
