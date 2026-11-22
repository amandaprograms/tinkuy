package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.EstanciaAnimal;
import com.protectora.tinkuy.enumerations.TipoEstanciaEnum;

import java.util.List;
import java.util.Set;

public interface EstanciaAnimalService {

    boolean estaAdoptado(Long animalId);

    boolean estaEnAcogida(Long animalId);

    List<Long> obtenerAnimalesConEstanciaVigente(Set<Long> animalesIds, TipoEstanciaEnum tipo);

    List<EstanciaAnimal> obtenerHistorialEstanciasPorAnimalId(Long animalId);
    
}