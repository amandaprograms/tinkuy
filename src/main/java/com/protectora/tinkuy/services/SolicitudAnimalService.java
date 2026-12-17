package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.CandidaturaAdopcion;
import com.protectora.tinkuy.entities.Solicitud;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface SolicitudAnimalService {

    List<CandidaturaAdopcion> obtenerPorAnimalId(Long animalId);

    Map<Long, Solicitud> obtenerUltimasSolicitudesActivas(Set<Long> animalesIds);
}