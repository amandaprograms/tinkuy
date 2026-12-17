package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ListadoPersonasDto {

    private Long id;
    private String nombre;
    private String apellidos;
    private String nombreCompleto;
    private String email;
    private String telefonoFormateado;
    private TipoDocumentoIdentidadEnum tipoDocumentoIdentidad;
    private String numeroDocumentoIdentidad;
    private boolean tieneConsentimientoRgpd;
    private boolean dadoDeBaja;
    private boolean adoptante;
    private boolean adoptanteActivo;
    private boolean personaAcogida;
    private boolean personaAcogidaActiva;
    private LocalDateTime fechaRegistro;
}