package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.enumerations.PrioridadSolicitudEnum;
import com.protectora.tinkuy.enumerations.TipoSolicitudEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = "persona")
@Table(name = "solicitud")
@Entity
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_solicitud", nullable = false, length = 20)
    private TipoSolicitudEnum tipoSolicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "prioridad_solicitud", nullable = false, length = 15)
    private PrioridadSolicitudEnum prioridadSolicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_solicitud", nullable = false, length = 30)
    private EstadoSolicitudEnum estadoSolicitud;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @Lob
    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

    @Lob
    @Column(name = "motivo_cancelacion")
    private String motivoCancelacion;

    @Lob
    @Column(name = "comentarios_solicitud")
    private String comentariosSolicitud;

    @Lob
    @Column(name = "comentarios_internos")
    private String comentariosInternos;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "persona_id", nullable = false)
    private Persona persona;
}
