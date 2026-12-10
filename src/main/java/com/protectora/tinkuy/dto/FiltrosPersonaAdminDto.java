package com.protectora.tinkuy.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FiltrosPersonaAdminDto {

    private String estado;
    private Boolean consentimientoRgpd;
    private String vinculacion;
}