package com.protectora.tinkuy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PasswordDto {

    @NotNull(message = "El identificador de usuario es obligatorio")
    private Long usuarioId;

    private String passwordActual;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La nueva contraseña debe tener entre 8 y 100 caracteres")
    private String nuevaPassword;

    @NotBlank(message = "Debes confirmar la nueva contraseña")
    private String confirmarPassword;
}