package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoAdopcionDto {

    private Long id;
    private LocalDate fechaFirma;
    private LocalDate fechaLimiteEsterilizacion;
    private LocalDate fechaEsterilizacionAcreditada;
    private String urlArchivo;
    private LocalDate fechaAnulacion;
    private LocalDate fechaResolucion;
    private LocalDate fechaExtincion;
    private String motivoFinalizacion;
    private String observaciones;
}