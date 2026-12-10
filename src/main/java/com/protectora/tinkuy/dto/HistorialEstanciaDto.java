package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.MotivoFinEstanciaEnum;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HistorialEstanciaDto {

    private TipoEstanciaEnum tipoEstancia;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private MotivoFinEstanciaEnum motivoFin;
    private String observaciones;
    private boolean actual;
    private Long animalId;
    private String nombreAnimal;
    private Long personaId;
    private String nombreResponsable;

}
