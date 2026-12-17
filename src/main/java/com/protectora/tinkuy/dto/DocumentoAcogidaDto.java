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
public class DocumentoAcogidaDto {

    private Long id;
    private String tipoDocumentoAcogida;
    private LocalDate fechaFirma;
    private LocalDate fechaFinPrevista;
    private String urlArchivo;
    private LocalDate fechaAnulacion;
    private LocalDate fechaResolucion;
}