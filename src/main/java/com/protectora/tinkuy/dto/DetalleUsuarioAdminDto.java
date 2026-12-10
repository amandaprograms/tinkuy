package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleUsuarioAdminDto {

    private Long id;

    private String nombreUsuario;
    private boolean activo;
    private boolean dadoDeBaja;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaUltimoAcceso;
    private LocalDateTime fechaBaja;

    private List<String> roles;

    private boolean vinculadaPersona;
    private Long personaId;
    private String nombreCompletoPersona;
    private String emailPersona;

}