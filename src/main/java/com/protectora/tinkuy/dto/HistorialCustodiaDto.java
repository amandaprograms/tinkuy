package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.MotivoFinCustodiaEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HistorialCustodiaDto {

    private String nombreResponsable;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private MotivoFinCustodiaEnum motivoFin;
    private String observaciones;
    private boolean actual;
}
