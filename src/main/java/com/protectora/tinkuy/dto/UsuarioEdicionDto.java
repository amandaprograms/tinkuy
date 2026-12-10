package com.protectora.tinkuy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UsuarioEdicionDto {

    @NotNull(message = "El identificador de usuario es obligatorio")
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 80, message = "El nombre de usuario no puede superar los 80 caracteres")
    private String nombreUsuario;

    private boolean activo;

    @NotEmpty(message = "Selecciona al menos un rol")
    private List<Long> rolIds = new ArrayList<>();
    
}