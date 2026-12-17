package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.EstanciaAnimal;
import com.protectora.tinkuy.entities.FichaAnimal;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;
import com.protectora.tinkuy.exceptions.AnimalNoEncontradoException;
import com.protectora.tinkuy.exceptions.ValidacionException;
import com.protectora.tinkuy.mappers.AnimalMapper;
import com.protectora.tinkuy.repositories.EstanciaAnimalRepository;
import com.protectora.tinkuy.repositories.FichaAnimalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class EstanciaAnimalServiceImpl implements EstanciaAnimalService {

    private final EstanciaAnimalRepository estanciaAnimalRepository;
    private final FichaAnimalRepository fichaAnimalRepository;
    private final AnimalMapper animalMapper;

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

    @Override
    @Transactional
    public void cambiarUbicacion(Long animalId, TipoEstanciaEnum nuevaUbicacion, LocalDateTime fechaInicio, String observaciones) {
        if (animalId == null) {
            throw new ValidacionException("El identificador del animal es obligatorio.");
        }
        if (nuevaUbicacion == null) {
            throw new ValidacionException("Debe indicar la nueva ubicación.");
        }
        if (fechaInicio == null) {
            throw new ValidacionException("Debe indicar la fecha y hora de inicio.");
        }

        FichaAnimal ficha = fichaAnimalRepository.findByAnimal_Id(animalId)
                .orElseThrow(() -> new AnimalNoEncontradoException("No se ha encontrado el animal"));

        if (ficha.getFechaFallecimiento() != null) {
            throw new ValidacionException("No se puede cambiar la ubicación de un animal fallecido.");
        }

        Animal animal = ficha.getAnimal();
        if (animal == null) {
            throw new AnimalNoEncontradoException("No se ha encontrado el animal");
        }

        boolean yaEstaEnMismaUbicacion = false;
        List<EstanciaAnimal> estanciasAbiertas = estanciaAnimalRepository.findByAnimalIdAndFechaFinIsNull(animalId);
        if (estanciasAbiertas != null && !estanciasAbiertas.isEmpty()) {
            for (EstanciaAnimal estancia : estanciasAbiertas) {
                if (estancia != null && nuevaUbicacion.equals(estancia.getTipoEstancia())) {
                    yaEstaEnMismaUbicacion = true;
                }
            }
            if (!yaEstaEnMismaUbicacion) {
                for (EstanciaAnimal estanciaActual : estanciasAbiertas) {
                    if (estanciaActual != null) {
                        estanciaActual.setFechaFin(fechaInicio);
                        estanciaAnimalRepository.save(estanciaActual);
                    }
                }
            }
        }

        if (!yaEstaEnMismaUbicacion) {
            String observacionesLimpias = null;
            if (observaciones != null && !observaciones.isBlank()) {
                observacionesLimpias = observaciones.trim();
            }

            EstanciaAnimal nuevaEstancia = animalMapper.toEstanciaAnimal(
                    animal,
                    nuevaUbicacion,
                    fechaInicio,
                    observacionesLimpias
            );

            estanciaAnimalRepository.save(nuevaEstancia);
        }
    }

}
