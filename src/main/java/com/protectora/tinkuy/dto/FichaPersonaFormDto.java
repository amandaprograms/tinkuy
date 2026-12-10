package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class FichaPersonaFormDto {

    @NotNull(message = "El tipo de documento de identidad es obligatorio")
    private TipoDocumentoIdentidadEnum tipoDocumentoIdentidad;

    @NotBlank(message = "El número de documento de identidad es obligatorio")
    @Size(max = 10, message = "El número de documento no puede superar los 10 caracteres")
    private String numeroDocumentoIdentidad;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;

    @NotBlank(message = "La dirección básica es obligatoria")
    @Size(max = 255, message = "La dirección básica no puede superar los 255 caracteres")
    private String direccionBasica;

    @Size(max = 255, message = "Los detalles de dirección no pueden superar los 255 caracteres")
    private String detallesDireccion;

    @NotBlank(message = "El código postal es obligatorio")
    @Size(max = 20, message = "El código postal no puede superar los 20 caracteres")
    private String codigoPostal;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 100, message = "La ciudad no puede superar los 100 caracteres")
    private String ciudad;

    @NotBlank(message = "La provincia o estado es obligatoria")
    @Size(max = 100, message = "La provincia o estado no puede superar los 100 caracteres")
    private String provinciaEstado;

    @NotNull(message = "El país es obligatorio")
    private Long paisId;
}