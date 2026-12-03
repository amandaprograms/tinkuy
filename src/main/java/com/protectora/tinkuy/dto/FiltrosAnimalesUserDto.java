package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FiltrosAnimalesUserDto {

    private Long especieId;
    private String edad;
    private String tamano;
    private String sexo;
    private boolean urgente;
}