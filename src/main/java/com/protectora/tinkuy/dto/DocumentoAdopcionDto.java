package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
    private LocalDateTime fechaAnulacion;
    private LocalDateTime fechaResolucion;
}