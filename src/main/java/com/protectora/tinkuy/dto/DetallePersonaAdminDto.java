package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetallePersonaAdminDto {

    private Long id;

    private String nombre;
    private String apellido1;
    private String apellido2;
    private String tipoDocumentoIdentidad;
    private String documentoIdentidad;
    private LocalDate fechaNacimiento;

    private Long usuarioId;
    private String nombreUsuario;

    private String telefono;
    private String email;
    private String direccion;
    private String codigoPostal;
    private String ciudad;
    private String provincia;
    private String localidad;
    private String pais;

    private boolean dadoDeBaja;
    private LocalDateTime fechaBaja;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaSupresionLegal;
    private LocalDateTime fechaConsentimientoRgpd;
    private boolean tieneConsentimientoRgpd;

    private boolean adoptante;
    private boolean adoptanteActivo;
    private boolean personaAcogida;
    private boolean personaAcogidaActiva;

    private String observaciones;

    private List<HistorialCustodiaDto> historialCustodias;
    private List<HistorialEstanciaDto> historialAcogidas;
    private List<DocumentoAdopcionDto> documentosAdopcion;
    private List<DocumentoAcogidaDto> documentosAcogida;

}