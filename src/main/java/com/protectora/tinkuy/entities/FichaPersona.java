package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.TipoDocumentoIdentidadEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@Table(name = "ficha_persona", uniqueConstraints = {@UniqueConstraint(name = "uk_ficha_persona_documento", columnNames = {"tipo_documento_identidad", "numero_documento_identidad"})})
@Entity
public class FichaPersona {

    @Id
    @Column(name = "persona_id")
    private Long id;

    @MapsId
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_id", nullable = false)
    private Persona persona;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento_identidad", nullable = false, length = 15)
    private TipoDocumentoIdentidadEnum tipoDocumentoIdentidad;

    @Column(name = "numero_documento_identidad", nullable = false, length = 10)
    private String numeroDocumentoIdentidad;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "direccion_basica", nullable = false)
    private String direccionBasica;

    @Column(name = "detalles_direccion")
    private String detallesDireccion;

    @Column(name = "codigo_postal", nullable = false, length = 20)
    private String codigoPostal;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Column(name = "provincia_estado", nullable = false, length = 100)
    private String provinciaEstado;

    @Column(name = "fecha_supresion_legal")
    private LocalDateTime fechaSupresionLegal;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pais_id", nullable = false)
    private Pais pais;

}
