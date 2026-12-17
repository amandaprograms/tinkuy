package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasSolicitudesAdminDto {

    private long totalSolicitudes;
    private long totalAceptadas;
    private long totalRechazadas;
    private long totalCanceladas;
}