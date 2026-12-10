package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FiltrosUsuariosAdminDto {

    private String rol;
    private String vinculoPersona;
    private String situacion;
    private String estado;
}