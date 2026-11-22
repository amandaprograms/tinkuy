package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.TipoViviendaEnum;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = "solicitud")
@Table(name = "cuestionario_inicial", uniqueConstraints = {@UniqueConstraint(name = "uk_cuestionario_inicial_solicitud", columnNames = "solicitud_id")})
@Entity
public class CuestionarioInicial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_vivienda", nullable = false, length = 20)
    private TipoViviendaEnum tipoVivienda;

    @Column(name = "numero_ninos_menores_6_anios", nullable = false)
    private int numeroNinosMenores6Anios;

    @Column(name = "numero_ninos_mayores_6_anios", nullable = false)
    private int numeroNinosMayores6Anios;

    @Column(name = "numero_perros", nullable = false)
    private int numeroPerros;

    @Column(name = "numero_gatos", nullable = false)
    private int numeroGatos;

    @Column(name = "numero_otros", nullable = false)
    private int numeroOtros;

    @Column(name = "dispone_licencia_ppp", nullable = false)
    private boolean disponeLicenciaPpp;

    @Column(name = "duracion_maxima_meses")
    private Integer duracionMaximaMeses;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private Solicitud solicitud;
}
