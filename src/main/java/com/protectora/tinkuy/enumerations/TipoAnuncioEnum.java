package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoAnuncioEnum {

    PERDIDO("Perdido"),
    ENCONTRADO("Encontrado");

    private final String etiqueta;
}
