package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MotivoFinEstanciaEnum {

    FIN_PREVISTO("Fin previsto"),
    ADOPCION("Adopción"),
    DEVOLUCION_ANTICIPADA("Devolución anticipada"),
    INCIDENCIA("Incidencia"),
    FALLECIMIENTO("Fallecimiento"),
    OTRO("Otro");

    private final String etiqueta;
}
