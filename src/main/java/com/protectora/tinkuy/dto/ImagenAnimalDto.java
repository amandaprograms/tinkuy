package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImagenAnimalDto {

    private Long id;
    private String urlArchivo;
    private String textoAlternativo;
    private int orden;
    private boolean principal;

}
