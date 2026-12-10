package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.DocumentoAdopcion;
import com.protectora.tinkuy.repositories.DocumentoAdopcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class DocumentoAdopcionServiceImpl implements DocumentoAdopcionService {

    private final DocumentoAdopcionRepository documentoAdopcionRepository;

    @Override
    public Optional<LocalDate> obtenerFechaLimiteEsterilizacionPorAnimalId(Long animalId) {

        Optional<LocalDate> fechaLimite = Optional.empty();
        if (animalId != null) {
            fechaLimite = documentoAdopcionRepository.obtenerFechaLimiteEsterilizacionPorAnimalId(animalId);
        }
        return fechaLimite;
    }

    @Override
    public List<DocumentoAdopcion> obtenerDocumentosPorAnimalId(Long animalId) {

        List<DocumentoAdopcion> documentos = new ArrayList<>();

        if (animalId != null) {
            documentos = documentoAdopcionRepository.obtenerDocumentosPorAnimalId(animalId);
        }

        return documentos;
    }

    @Override
    public Optional<DocumentoAdopcion> obtenerPorIdYAnimalId(Long id, Long animalId) {

        Optional<DocumentoAdopcion> documento = Optional.empty();

        if (id != null && animalId != null) {
            documento = documentoAdopcionRepository.findByIdAndCustodiaAnimal_Animal_Id(id, animalId);
        }

        return documento;
    }

    @Override
    public Optional<DocumentoAdopcion> obtenerPorIdYPersonaId(Long id, Long personaId) {

        Optional<DocumentoAdopcion> documento = Optional.empty();

        if (id != null && personaId != null) {
            documento = documentoAdopcionRepository.obtenerPorIdYPersonaId(id, personaId);
        }

        return documento;
    }

}