package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MotivoExtincionDocumentoVinculanteEnum {

    FIN_PLAZO_PREVISTO("Fin del plazo previsto"),
    CUMPLIMIENTO_CONDICIONES("Cumplimiento de las condiciones del contrato"),
    FALLECIMIENTO_ANIMAL("Fallecimiento del animal"),
    FALLECIMIENTO_REPRESENTATE_LEGAL("Fallecimiento del representante legal"),
    OTRO_MOTIVO("Otro motivo");

    private final String etiqueta;
}