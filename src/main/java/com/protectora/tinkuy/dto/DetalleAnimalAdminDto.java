package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.entities.ImagenAnimal;
import com.protectora.tinkuy.enumerations.SexoAnimalEnum;
import com.protectora.tinkuy.enumerations.TamanoAnimalEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleAnimalAdminDto {

    private Long id;

    private String nombre;
    private String especie;
    private String raza;
    private SexoAnimalEnum sexo;
    private TamanoAnimalEnum tamano;

    private String edadFormateada;
    private Boolean fechaNacimientoEstimada;
    private LocalDate fechaNacimiento;

    private boolean fallecido;
    private LocalDate fechaFallecimiento;
    private Boolean fechaFallecimientoEstimada;

    private String numeroMicrochip;
    private LocalDateTime fechaAlta;
    private Boolean ppp;

    private Boolean esterilizado;
    private Boolean desparasitadoInterno;
    private Boolean desparasitadoExterno;
    private Boolean vacunasAlDia;

    private Boolean compatibilidadPerros;
    private Boolean compatibilidadGatos;
    private Boolean compatibilidadNinos;
    private boolean urgente;
    private String motivoUrgencia;
    private String detalleUrgencia;

    private String historia;
    private String situacionActual;

    private LocalDate fechaLimiteEsterilizacion;

    private String localizacionActual;
    private String responsableLegal;

    private List<ImagenAnimal> imagenes;
    private List<HistorialEstanciaDto> historialEstancias;
    private List<HistorialCustodiaDto> historialCustodias;
    private List<DocumentoAdopcionDto> documentosAdopcion;
    private List<DocumentoAcogidaDto> documentosAcogida;

}