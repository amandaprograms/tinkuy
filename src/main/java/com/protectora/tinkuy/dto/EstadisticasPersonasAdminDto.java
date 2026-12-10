package com.protectora.tinkuy.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadisticasPersonasAdminDto {

    private long totalAdoptantes;
    private long totalAdoptantesActivos;
    private long totalAcogida;
    private long totalAcogidaActivos;
}