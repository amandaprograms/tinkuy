package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.TipoDocumentoCuestionarioEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = "solicitud")
@Table(name = "cuestionario_documento")
@Entity
public class CuestionarioDocumento {

    @Id
    @Column(name = "solicitud_id")
    private Long id;

    @MapsId
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private Solicitud solicitud;

    @Column(name = "url_archivo", nullable = false, length = 500)
    private String urlArchivo;

    @Column(name = "hash_integridad", nullable = false, length = 64)
    private String hashIntegridad;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 15)
    private TipoDocumentoCuestionarioEnum tipoDocumento;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

}
