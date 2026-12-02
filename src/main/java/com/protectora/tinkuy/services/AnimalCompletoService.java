package com.protectora.tinkuy.services;

import com.protectora.tinkuy.dto.AnimalCompletoDto;
import com.protectora.tinkuy.entities.FichaAnimal;

public interface AnimalCompletoService {

    void agregarAnimalCompleto(AnimalCompletoDto animalCompletoDto);

    FichaAnimal obtenerAnimalCompletoParaEditar(Long id);
    
    void editarAnimalCompleto(Long id, AnimalCompletoDto animalCompletoDto);

}