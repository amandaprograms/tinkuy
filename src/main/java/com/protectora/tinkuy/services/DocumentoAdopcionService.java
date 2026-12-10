package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.DocumentoAdopcion;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DocumentoAdopcionService {

    Optional<LocalDate> obtenerFechaLimiteEsterilizacionPorAnimalId(Long animalId);

    List<DocumentoAdopcion> obtenerDocumentosPorAnimalId(Long animalId);

    Optional<DocumentoAdopcion> obtenerPorIdYAnimalId(Long id, Long animalId);

    Optional<DocumentoAdopcion> obtenerPorIdYPersonaId(Long id, Long personaId);
}