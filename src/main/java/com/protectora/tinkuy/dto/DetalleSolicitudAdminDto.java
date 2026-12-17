package com.protectora.tinkuy.dto;

import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.Solicitud;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleSolicitudAdminDto {

    private Solicitud solicitud;
    private String nombrePersona;
    private Animal animal;
    private String vinculoEtiqueta;
    
}
