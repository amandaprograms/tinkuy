package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListadoSolicitudesAdminDto {

    private Long id;
    private TipoSolicitudEnum tipo;
    private EstadoSolicitudEnum estado;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaResolucion;
    private String nombrePersona;
    private String nombreAnimal;
    private boolean documentoVinculanteFormalizado;
    private boolean animalFallecido;
}