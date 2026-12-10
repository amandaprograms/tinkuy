package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.FichaPersonaFormDto;
import com.protectora.tinkuy.entities.FichaPersona;

public interface FichaPersonaService {

    FichaPersonaFormDto cargarFormulario(Long personaId);

    boolean estaCompleta(Long personaId);

    FichaPersona guardarDesdeSolicitud(Long personaId, FichaPersonaFormDto dto);
}