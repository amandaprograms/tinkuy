package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.MotivoUrgenciaEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = "animal")
@Table(name = "ficha_animal")
@Entity
public class FichaAnimal {

    @Id
    @Column(name = "animal_id")
    private Long id;

    @MapsId
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @Column(name = "numero_microchip", unique = true, length = 15)
    private String numeroMicrochip;

    @Column(name = "fecha_alta", nullable = false)
    private LocalDateTime fechaAlta;

    @Column(nullable = false)
    private boolean urgente;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_urgencia", length = 30)
    private MotivoUrgenciaEnum motivoUrgencia;

    @Lob
    @Column(name = "detalle_urgencia")
    private String detalleUrgencia;

    @Column(name = "fecha_fallecimiento")
    private LocalDate fechaFallecimiento;

    @Column(name = "es_fecha_fallecimiento_estimada")
    private Boolean esFechaFallecimientoEstimada;

    @Lob
    @Column(name = "historia")
    private String historia;

    @Column(name = "desparasitado_externo")
    private Boolean desparasitadoExterno;

    @Column(name = "desparasitado_interno")
    private Boolean desparasitadoInterno;

    @Column(name = "vacunas_al_dia")
    private Boolean vacunasAlDia;

    @Column(name = "compatibilidad_perros")
    private Boolean compatibilidadPerros;

    @Column(name = "compatibilidad_gatos")
    private Boolean compatibilidadGatos;

    @Column(name = "compatibilidad_ninos")
    private Boolean compatibilidadNinos;

    @Column(name = "disponible_adopcion", nullable = false)
    private boolean disponibleAdopcion;

    @Column(name = "disponible_acogida", nullable = false)
    private boolean disponibleAcogida;

}
