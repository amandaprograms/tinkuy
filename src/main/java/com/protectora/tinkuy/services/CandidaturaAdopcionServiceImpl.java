package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.CandidaturaAdopcion;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import com.protectora.tinkuy.repositories.CandidaturaAdopcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class CandidaturaAdopcionServiceImpl implements CandidaturaAdopcionService {

    private final CandidaturaAdopcionRepository candidaturaAdopcionRepository;

    @Override
    public List<CandidaturaAdopcion> findByAnimalId(Long animalId) {

        return candidaturaAdopcionRepository.findByAnimalId(animalId);
    }

    @Override
    public List<CandidaturaAdopcion> obtenerUltimasSolicitudesActivas(Set<Long> animalesIds, List<EstadoSolicitudEnum> estados) {

        return candidaturaAdopcionRepository.obtenerUltimasSolicitudesActivas(animalesIds, estados);
    }

}
