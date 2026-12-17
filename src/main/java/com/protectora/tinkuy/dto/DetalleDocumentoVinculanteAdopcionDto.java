package com.protectora.tinkuy.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleDocumentoVinculanteAdopcionDto {

    private Long documentoId;
    private Long solicitudId;
    private Long custodiaId;
    private Long animalId;
    private Long fichaId;
    private Long personaId;

    private String nombreAnimal;
    private String nombrePersona;
    private String urlArchivo;

    private LocalDate fechaFirma;
    private LocalDate fechaLimiteEsterilizacion;
    private LocalDate fechaEsterilizacionAcreditada;
    private boolean animalEsterilizado;

    private LocalDate fechaAnulacion;
    private String motivoAnulacion;
    private LocalDate fechaResolucion;
    private String motivoResolucion;
    private LocalDate fechaExtincion;
    private String observaciones;

    private boolean vigente;
    private String estadoEtiqueta;
    private String returnUrl;
}