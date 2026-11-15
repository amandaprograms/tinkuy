package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EstadoCandidaturaAdopcionEnum {

    PROPUESTO("Propuesto"),
    FORMALIZADO("Formalizado"),
    DESCARTADO("Descartado"),
    FINALIZADO("Finalizado"),
    CANCELADO("Cancelado");

    private final String etiqueta;
}