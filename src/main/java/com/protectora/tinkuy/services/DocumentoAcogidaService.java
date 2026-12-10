package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.DocumentoAcogida;

import java.util.List;
import java.util.Optional;

public interface DocumentoAcogidaService {

    List<DocumentoAcogida> obtenerDocumentosPorAnimalId(Long animalId);

    Optional<DocumentoAcogida> obtenerPorIdYAnimalId(Long id, Long animalId);

    Optional<DocumentoAcogida> obtenerPorIdYPersonaId(Long id, Long personaId);
}