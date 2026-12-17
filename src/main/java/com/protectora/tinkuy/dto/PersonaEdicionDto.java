package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaEdicionDto {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @NotBlank(message = "El primer apellido es obligatorio")
    @Size(max = 100, message = "El primer apellido no puede superar los 100 caracteres")
    private String apellido1;

    @Size(max = 100, message = "El segundo apellido no puede superar los 100 caracteres")
    private String apellido2;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    @Size(max = 150, message = "El correo electrónico no puede superar los 150 caracteres")
    private String email;

    @Size(max = 10, message = "El prefijo no puede superar los 10 caracteres")
    private String prefijoPais;

    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    private String telefono;

    @NotNull(message = "El tipo de documento es obligatorio")
    private TipoDocumentoIdentidadEnum tipoDocumentoIdentidad;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 10, message = "El número de documento no puede superar los 10 caracteres")
    private String numeroDocumentoIdentidad;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
    private String direccionBasica;

    @Size(max = 255, message = "Los detalles de dirección no pueden superar los 255 caracteres")
    private String detallesDireccion;

    @NotBlank(message = "El código postal es obligatorio")
    @Size(max = 20, message = "El código postal no puede superar los 20 caracteres")
    private String codigoPostal;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 100, message = "La ciudad no puede superar los 100 caracteres")
    private String ciudad;

    @NotBlank(message = "La provincia es obligatoria")
    @Size(max = 100, message = "La provincia no puede superar los 100 caracteres")
    private String provinciaEstado;

    @NotNull(message = "El país es obligatorio")
    private Long paisId;
}