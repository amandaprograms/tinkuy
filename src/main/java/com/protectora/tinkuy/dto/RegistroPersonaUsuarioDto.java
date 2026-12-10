package com.protectora.tinkuy.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistroPersonaUsuarioDto {

    private String nombre;
    private String apellido1;
    private String apellido2;
    private String prefijoPais;
    private String telefono;
    private String email;
    private boolean consentimientoRgpd;

    private String nombreUsuario;
    private String password;
    private String confirmarPassword;
}