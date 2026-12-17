package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.MotivoAnulacionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.MotivoExtincionDocumentoVinculanteEnum;
import com.protectora.tinkuy.enumerations.MotivoResolucionDocumentoVinculanteEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
public abstract class DocumentoVinculante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_firma")
    private LocalDate fechaFirma;

    @Column(name = "fecha_anulacion")
    private LocalDate fechaAnulacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_anulacion")
    private MotivoAnulacionDocumentoVinculanteEnum motivoAnulacion;

    @Column(name = "fecha_resolucion")
    private LocalDate fechaResolucion;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_resolucion")
    private MotivoResolucionDocumentoVinculanteEnum motivoResolucion;

    @Column(name = "fecha_extincion")
    private LocalDate fechaExtincion;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_extincion")
    private MotivoExtincionDocumentoVinculanteEnum motivoExtincion;

    @Column(name = "url_archivo", length = 255)
    private String urlArchivo;

    @Column(name = "hash_integridad", length = 64)
    private String hashIntegridad;

    @Column(name = "observaciones", length = 1000)
    private String observaciones;
}