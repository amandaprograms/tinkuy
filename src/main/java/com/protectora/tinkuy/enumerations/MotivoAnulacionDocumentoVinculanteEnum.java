package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MotivoAnulacionDocumentoVinculanteEnum {

    ERROR_ADMINISTRATIVO("Error administrativo"),
    DATOS_INCORRECTOS("Datos incorrectos en el contrato"),
    DESISTIMIENTO_PREVIO("Desistimiento previo"),
    DOCUMENTACION_INCOMPLETA("Documentación incompleta o no válida"),
    OTRO_MOTIVO("Otro motivo");

    private final String etiqueta;
}