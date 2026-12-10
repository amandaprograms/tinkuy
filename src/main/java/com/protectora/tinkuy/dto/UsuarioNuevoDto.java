package com.protectora.tinkuy.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UsuarioNuevoDto {

    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 80, message = "El nombre de usuario no puede superar los 80 caracteres")
    private String nombreUsuario;

    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String password;

    private boolean activo = true;

    @NotEmpty(message = "Selecciona al menos un rol")
    private List<Long> rolIds = new ArrayList<>();

    private boolean crearPersona;

    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @Size(max = 100, message = "El primer apellido no puede superar los 100 caracteres")
    private String apellido1;

    @Size(max = 100, message = "El segundo apellido no puede superar los 100 caracteres")
    private String apellido2;

    @Pattern(regexp = "^$|^[0-9]{1,4}$", message = "Introduce un prefijo válido")
    @Size(max = 5, message = "El prefijo de país no puede superar los 5 caracteres")
    private String prefijoPais;

    @Pattern(regexp = "^$|^[0-9]{6,15}$", message = "Introduce un teléfono")
    @Size(max = 15, message = "El teléfono no puede superar los 15 caracteres")
    private String telefono;

    @Email(message = "Introduce un correo electrónico válido")
    @Size(max = 255, message = "El correo electrónico no puede superar los 255 caracteres")
    private String email;

    private boolean consentimientoRgpd;
}