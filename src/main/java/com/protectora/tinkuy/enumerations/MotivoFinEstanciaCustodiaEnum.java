package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MotivoFinEstanciaCustodiaEnum {

    ANULACION_CONTRATO("Anulación del contrato"),
    RESOLUCION_CONTRATO("Resolución del contrato"),
    EXTINCION_CONTRATO("Extinción del contrato"),
    CANCELACION_SOLICITUD("Cancelación de solicitud"),
    ADOPCION("Adopción"),
    ACOGIDA("Acogida"),
    FALLECIMIENTO("Fallecimiento"),
    OTRO("Otro");

    private final String etiqueta;
}