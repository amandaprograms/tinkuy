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
public class ListadoUsuariosAdminDto {

    private Long id;
    private String nombreUsuario;
    private String personaNombreCompleto;
    private List<String> roles;
    private boolean activo;
    private boolean dadoDeBaja;
    private LocalDateTime fechaAlta;
    private LocalDateTime fechaUltimoAcceso;
}