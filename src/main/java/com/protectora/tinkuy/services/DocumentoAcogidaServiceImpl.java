package com.protectora.tinkuy.services;

import com.protectora.tinkuy.entities.DocumentoAcogida;
import com.protectora.tinkuy.repositories.DocumentoAcogidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class DocumentoAcogidaServiceImpl implements DocumentoAcogidaService {

    private final DocumentoAcogidaRepository documentoAcogidaRepository;

    @Override
    public List<DocumentoAcogida> obtenerDocumentosPorAnimalId(Long animalId) {

        List<DocumentoAcogida> documentos = Collections.emptyList();

        if (animalId != null) {
            documentos = documentoAcogidaRepository.obtenerDocumentosPorAnimalId(animalId);
        }

        return documentos;
    }

    @Override
    public Optional<DocumentoAcogida> obtenerPorIdYAnimalId(Long id, Long animalId) {

        Optional<DocumentoAcogida> documento = Optional.empty();

        if (id != null && animalId != null) {
            documento = documentoAcogidaRepository.findByIdAndEstanciaAnimal_Animal_Id(id, animalId);
        }

        return documento;
    }
}
