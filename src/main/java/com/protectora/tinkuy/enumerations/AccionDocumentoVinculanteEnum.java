package com.protectora.tinkuy.enumerations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccionDocumentoVinculanteEnum {

    RESOLVER("Resolver contrato"),
    ANULAR("Anular contrato"),
    EXTINGUIR("Extinguir contrato");

    private final String etiqueta;
}