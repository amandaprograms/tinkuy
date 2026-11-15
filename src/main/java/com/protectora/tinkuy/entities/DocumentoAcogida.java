package com.protectora.tinkuy.entities;

import com.protectora.tinkuy.enumerations.TipoDocumentoAcogidaEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"estanciaAnimal", "documentoAnterior"})
@Table(name = "documento_acogida")
@Entity
public class DocumentoAcogida extends DocumentoVinculante {

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento_acogida", nullable = false, length = 20)
    private TipoDocumentoAcogidaEnum tipoDocumentoAcogida;

    @Column(name = "fecha_fin_prevista", nullable = false)
    private LocalDate fechaFinPrevista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_anterior_id", unique = true)
    private DocumentoAcogida documentoAnterior;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "estancia_animal_id", nullable = false)
    private EstanciaAnimal estanciaAnimal;
}
