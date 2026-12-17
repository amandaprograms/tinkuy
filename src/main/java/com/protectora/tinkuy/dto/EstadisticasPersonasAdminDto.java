package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasPersonasAdminDto {

    private long totalAdoptantes;
    private long totalAdoptantesActivos;
    private long totalAcogida;
    private long totalAcogidaActivos;
}