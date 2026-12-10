package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistroSolicitudDto {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 80, message = "El nombre de usuario debe tener entre 3 y 80 caracteres")
    private String nombreUsuario;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    @NotBlank(message = "Debes confirmar la contraseña")
    private String confirmarPassword;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @NotBlank(message = "El primer apellido es obligatorio")
    @Size(max = 100, message = "El primer apellido no puede superar los 100 caracteres")
    private String apellido1;

    @Size(max = 100, message = "El segundo apellido no puede superar los 100 caracteres")
    private String apellido2;

    @Size(max = 5, message = "El prefijo del país no puede superar los 5 caracteres")
    private String prefijoPais;

    @Size(max = 15, message = "El teléfono no puede superar los 15 caracteres")
    private String telefono;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Introduce una dirección de correo electrónico válida")
    @Size(max = 255, message = "El correo electrónico es demasiado largo")
    private String email;

    @AssertTrue(message = "Debes aceptar el consentimiento RGPD para continuar")
    private boolean consentimientoRgpd;

    @NotNull(message = "Debes indicar el tipo de solicitud")
    private TipoSolicitudEnum tipoSolicitud = TipoSolicitudEnum.ADOPCION;

    private Long animalId;

    @Size(max = 2000, message = "Los comentarios no pueden superar los 2000 caracteres")
    private String comentarios;

    @NotNull(message = "Debes seleccionar el cuestionario en PDF")
    private MultipartFile archivoCuestionario;
}