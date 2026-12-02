package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.FichaAnimal;

import java.time.LocalDate;

public interface AnimalFallecimientoService {

    void procesarFallecimiento(FichaAnimal ficha, LocalDate fechaFallecimiento);
}