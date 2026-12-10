package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasUsuariosAdminDto {

    private long totalUsuarios;
    private long totalActivos;
    private long totalVigentes;
    private long totalVinculados;
}