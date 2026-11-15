package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.CandidaturaAdopcion;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;

import java.util.List;
import java.util.Set;

public interface CandidaturaAdopcionService {

    List<CandidaturaAdopcion> obtenerUltimasSolicitudesActivas(Set<Long> animalesIds, List<EstadoSolicitudEnum> estados);

    List<CandidaturaAdopcion> findByAnimalId(Long animalId);

}