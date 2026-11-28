package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.EstanciaAnimal;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import com.protectora.tinkuy.repositories.EstanciaAnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class EstanciaAnimalServiceImpl implements EstanciaAnimalService {

    private final EstanciaAnimalRepository estanciaAnimalRepository;

    @Override
    public boolean estaAdoptado(Long animalId) {

        boolean adoptado = false;

        if (animalId != null) {
            adoptado = estanciaAnimalRepository.existsByAnimalIdAndTipoEstanciaAndFechaFinIsNull(animalId, TipoEstanciaEnum.ADOPCION);
        }

        return adoptado;
    }

    @Override
    public boolean estaEnAcogida(Long animalId) {

        boolean enAcogida = false;

        if (animalId != null) {
            enAcogida = estanciaAnimalRepository.existsByAnimalIdAndTipoEstanciaAndFechaFinIsNull(animalId, TipoEstanciaEnum.ACOGIDA);
        }

        return enAcogida;
    }

    @Override
    public List<Long> obtenerAnimalesConEstanciaVigente(Set<Long> animalesIds, TipoEstanciaEnum tipo) {

        List<Long> resultado = new ArrayList<>();

        if (animalesIds != null && !animalesIds.isEmpty() && tipo != null) {
            resultado = estanciaAnimalRepository.obtenerAnimalesConEstanciaVigente(animalesIds, tipo);
        }

        return resultado;
    }

    @Override
    public List<EstanciaAnimal> obtenerHistorialEstanciasPorAnimalId(Long animalId) {

        List<EstanciaAnimal> historialEstancias = new ArrayList<>();

        if (animalId != null) {
            historialEstancias = estanciaAnimalRepository.findByAnimalIdOrderByFechaInicioDesc(animalId);
        }

        return historialEstancias;
    }

}
