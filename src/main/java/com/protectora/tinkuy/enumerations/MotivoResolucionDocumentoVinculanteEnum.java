package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MotivoResolucionDocumentoVinculanteEnum {

    DEVOLUCION_ANIMAL("Devolución del animal"),
    INCUMPLIMIENTO_CONDICIONES("Incumplimiento de las condiciones del contrato"),
    CAMBIO_CIRCUNSTANCIAS("Cambio de circunstancias del adoptante"),
    PROBLEMAS_CONVIVENCIA("Problemas de convivencia o adaptación"),
    OTRO_MOTIVO("Otro motivo");

    private final String etiqueta;
}