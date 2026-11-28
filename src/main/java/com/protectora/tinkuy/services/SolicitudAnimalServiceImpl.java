package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.CandidaturaAdopcion;
import com.protectora.tinkuy.entities.Solicitud;
import com.protectora.tinkuy.enumerations.EstadoSolicitudEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class SolicitudAnimalServiceImpl implements SolicitudAnimalService {

    private final CandidaturaAdopcionService candidaturaAdopcionService;

    @Override
    public List<CandidaturaAdopcion> obtenerPorAnimalId(Long animalId) {

        List<CandidaturaAdopcion> resultado = new ArrayList<>();

        if (animalId != null) {

            resultado = candidaturaAdopcionService.findByAnimalId(animalId);
        }

        return resultado;
    }

    @Override
    public Map<Long, Solicitud> obtenerUltimasSolicitudesActivas(Set<Long> animalesIds) {

        Map<Long, Solicitud> resultado = new HashMap<>();

        if (animalesIds != null && !animalesIds.isEmpty()) {

            List<EstadoSolicitudEnum> estadosActivos = new ArrayList<>();

            estadosActivos.add(EstadoSolicitudEnum.PENDIENTE);
            estadosActivos.add(EstadoSolicitudEnum.ESPERANDO_CUESTIONARIO);
            estadosActivos.add(EstadoSolicitudEnum.ESPERANDO_REVISION);
            estadosActivos.add(EstadoSolicitudEnum.EN_TRAMITE);
            estadosActivos.add(EstadoSolicitudEnum.APROBADA);

            List<CandidaturaAdopcion> candidaturas = candidaturaAdopcionService.obtenerUltimasSolicitudesActivas(animalesIds, estadosActivos);

            for (CandidaturaAdopcion candidatura : candidaturas) {

                Long animalId = candidatura.getAnimal().getId();

                Solicitud solicitud = candidatura.getSolicitud();

                resultado.put(animalId, solicitud);
            }
        }

        return resultado;
    }

}
