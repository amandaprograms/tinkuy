package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.EstadoAnuncioEnum;
import com.protectora.tinkuy.enumerations.SexoAnimalEnum;
import com.protectora.tinkuy.enumerations.TamanoAnimalEnum;
import com.protectora.tinkuy.enumerations.TipoAnuncioEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"animal", "solicitud"})
@Table(name = "anuncio")
@Entity
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @Column(name = "fecha_ultima_renovacion")
    private LocalDateTime fechaUltimaRenovacion;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_notificacion_encontrado")
    private LocalDateTime fechaNotificacionEncontrado;

    @Column(name = "encontrado_notificado")
    private Boolean encontradoNotificado;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anuncio", nullable = false, length = 15)
    private EstadoAnuncioEnum estadoAnuncio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_anuncio", nullable = false, length = 15)
    private TipoAnuncioEnum tipoAnuncio;

    @Column(name = "es_perdida_interna", nullable = false)
    private boolean esPerdidaInterna;

    @Column(nullable = false, length = 100)
    private String provincia;

    @Column(nullable = false, length = 100)
    private String localidad;

    @Column(length = 150)
    private String zona;

    @Lob
    private String descripcionPublicada;

    @Column(name = "nombre_publicado", length = 100)
    private String nombrePublicado;

    @Enumerated(EnumType.STRING)
    @Column(name = "sexo_publicado", length = 20)
    private SexoAnimalEnum sexoPublicado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tamano_publicado", length = 20)
    private TamanoAnimalEnum tamanoPublicado;

    @Column(name = "edad_meses_publicada")
    private Integer edadMesesPublicada;

    @Column(name = "url_imagen", nullable = false, length = 500)
    private String urlImagen;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", unique = true)
    private Solicitud solicitud;
}
