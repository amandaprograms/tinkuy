package com.protectora.tinkuy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EstadisticasAnimalesAdminDto {

    private Long totalAnimalesRegistrados;
    private Long totalUrgentes;
    private Long totalEnAdopcion;
    private Long totalAdoptados;
}
