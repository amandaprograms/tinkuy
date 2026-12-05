package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.enumerations.SexoAnimalEnum;
import com.protectora.tinkuy.enumerations.TamanoAnimalEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleAnimalUserDto {

    private Long id;
    private String nombre;
    private String especie;
    private String raza;
    private SexoAnimalEnum sexo;
    private TamanoAnimalEnum tamano;
    private String edadFormateada;
    private Boolean ppp;
    private boolean urgente;
    private String motivoUrgencia;
    private String detalleUrgencia;
    private String historia;
    private Boolean esterilizado;
    private Boolean desparasitadoInterno;
    private Boolean desparasitadoExterno;
    private Boolean vacunasAlDia;
    private Boolean compatibilidadPerros;
    private Boolean compatibilidadGatos;
    private Boolean compatibilidadNinos;
    private List<ImagenAnimal> imagenes;

}