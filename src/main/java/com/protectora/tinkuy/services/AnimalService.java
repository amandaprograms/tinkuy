package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.Animal;
import com.protectora.tinkuy.entities.ImagenAnimal;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface AnimalService {

    List<Animal> obtenerTodos();

    Animal obtenerPorId(Long id);

    Animal agregar(Animal animal);

    Animal editar(Animal animal);

    List<ImagenAnimal> obtenerImagenesPorAnimalIds(Set<Long> animalIds);

    List<ImagenAnimal> obtenerImagenesPrincipalesPorAnimalIds(Set<Long> animalIds);

    List<ImagenAnimal> obtenerImagenesPorAnimalId(Long animalId);

    void confirmarEsterilizacion(Long id);

    void confirmarEsterilizacion(Long id, LocalDate fechaEsterilizacionAcreditada);
}
