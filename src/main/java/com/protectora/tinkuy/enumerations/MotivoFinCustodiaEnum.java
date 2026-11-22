package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MotivoFinCustodiaEnum {

    FIN_PREVISTO("Fin previsto"),
    DEVOLUCION_PROPIETARIO("Devolución al propietario"),
    CAMBIO_CUSTODIA("Cambio de custodia"),
    TRASLADO_PROTECTORA("Traslado a protectora"),
    RENUNCIA_CUSTODIA("Renuncia a la custodia"),
    INCIDENCIA("Incidencia"),
    FALLECIMIENTO("Fallecimiento"),
    OTRO("Otro");

    private final String etiqueta;
}