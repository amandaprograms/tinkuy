package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.EstadoPropuestaAcogidaEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"solicitud", "animal"})
@Table(name = "propuesta_acogida")
@Entity
public class PropuestaAcogida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_propuesta", nullable = false, length = 15)
    private EstadoPropuestaAcogidaEnum estadoPropuesta;

    @Column(name = "fecha_propuesta", nullable = false)
    private LocalDateTime fechaPropuesta;

    @Column(name = "fecha_limite_respuesta", nullable = false)
    private LocalDateTime fechaLimiteRespuesta;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Lob
    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Column(name = "fecha_retirada")
    private LocalDateTime fechaRetirada;

    @Lob
    @Column(name = "motivo_retirada")
    private String motivoRetirada;

    @Lob
    private String observaciones;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private Solicitud solicitud;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;
}
