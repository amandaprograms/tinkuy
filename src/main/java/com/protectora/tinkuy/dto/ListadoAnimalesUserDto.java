package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.SexoAnimalEnum;
import com.protectora.tinkuy.enumerations.TamanoAnimalEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ListadoAnimalesUserDto {

    private Long id;
    private String nombre;
    private String archivoUrl;
    private String textoAlt;
    private String edadFormateada;
    private SexoAnimalEnum sexo;
    private TamanoAnimalEnum tamano;
    private boolean urgente;
    private String especie;
    private String raza;
    private String historia;

}
